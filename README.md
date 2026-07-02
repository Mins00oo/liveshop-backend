# 해피수주 백엔드 (Spring Boot)

라이브커머스 "해피수주"의 백엔드 API 서버.

- Java 17 / Spring Boot 3.3.x (Gradle Groovy DSL)
- PostgreSQL + MyBatis + Flyway
- Spring Security + JWT(관리자 인증) / Swagger UI
- 최상위 패키지: `com.happysuju`
- 전역 API 프리픽스: `/api/v1` (`com.happysuju.domain` 하위 컨트롤러에 자동 부여)

---

## 1. 사전 준비

### 1-1. gradle-wrapper.jar 생성 (최초 1회, 필수)

이 저장소에는 래퍼 텍스트 파일(`gradlew`, `gradlew.bat`,
`gradle/wrapper/gradle-wrapper.properties`)만 포함되어 있고,
바이너리인 `gradle/wrapper/gradle-wrapper.jar` 는 포함되어 있지 않습니다.
아래 중 하나로 생성하세요.

- **IntelliJ IDEA로 열기**: `backend` 폴더를 열면 Gradle이 래퍼 jar을 자동 생성합니다.
- **로컬에 Gradle이 설치된 경우**:
  ```bash
  cd backend
  gradle wrapper --gradle-version 8.10.2
  ```
  이후부터는 `./gradlew` (Windows: `gradlew.bat`) 로 빌드/실행할 수 있습니다.

### 1-2. DB 먼저 기동

스키마는 이 백엔드의 **Flyway** 가 부팅 시 적용합니다(DB 컨테이너는 빈 DB로 시작).
DB를 먼저 띄우세요.

```bash
cd ../db
docker compose up -d       # PostgreSQL 17 기동 (기본 localhost:5432)
```

기본 접속값(변경은 `db/.env`): db=`happysuju`, user=`happysuju`, password=`happysuju_dev`

### 1-3. 로컬 환경변수(.env) 준비

`spring-dotenv` 가 `backend/.env` 를 읽어 `application.yml` 의 `${...}` 를 채웁니다.

```bash
cd ../backend
cp .env.example .env
# .env 를 열어 JWT_SECRET 등을 실제 값으로 수정
```

주요 변수(`.env.example` 참고):

| 변수 | 설명 | 예시/기본 |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | 활성 프로파일 | `local` |
| `SERVER_PORT` | 서버 포트 | `8080` |
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/happysuju` |
| `DB_USERNAME` / `DB_PASSWORD` | DB 계정 | `happysuju` / `happysuju_dev` |
| `JWT_SECRET` | JWT 서명 키(32바이트+ 권장 48바이트) | `openssl rand -base64 48` |
| `JWT_ACCESS_EXP_MIN` | 액세스 토큰 만료(분) | `120` |
| `CORS_ALLOWED_ORIGINS` | 허용 오리진(콤마) | `http://localhost:5173,...` |

> 운영(prod)에서는 `.env` 를 쓰지 않고 실제 OS 환경변수로 위 값을 주입합니다.

---

## 2. 빌드 & 실행

```bash
cd backend

# 빌드
./gradlew build            # Windows: gradlew.bat build

# 실행 (로컬)
./gradlew bootRun          # Windows: gradlew.bat bootRun

# 또는 jar 실행
./gradlew bootJar
java -jar build/libs/happysuju-backend-0.0.1-SNAPSHOT.jar
```

부팅 시 Flyway 가 `src/main/resources/db/migration/V1__init.sql` 을 적용합니다.

### 운영 프로파일로 실행

```bash
SPRING_PROFILES_ACTIVE=prod \
DB_URL=... DB_USERNAME=... DB_PASSWORD=... JWT_SECRET=... \
java -jar build/libs/happysuju-backend-0.0.1-SNAPSHOT.jar
```

---

## 3. 확인용 엔드포인트

- 헬스 체크(공개): `GET http://localhost:8080/api/v1/health` → `{"success":true,"code":"OK","data":"ok",...}`
- Actuator health(공개): `GET http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI 문서: `http://localhost:8080/v3/api-docs`
- 관리자 로그인(공개): `POST http://localhost:8080/api/v1/admin/auth/login`
  ```json
  { "email": "admin@happysuju.com", "password": "your-password" }
  ```
  응답의 `data.accessToken` 을 이후 관리자 API 호출 시
  `Authorization: Bearer <token>` 헤더로 전달합니다.

> `admin_user` 초기 계정은 아직 시드하지 않았습니다(다음 단계).
> 임시로 확인하려면 DB에 BCrypt 해시로 직접 1행 INSERT 하세요.

---

## 4. 보안 정책 요약

- Stateless(세션 미사용), CSRF off, CORS 허용(shopper/admin 오리진).
- 공개(permitAll): `/api/v1/admin/auth/login`, `/swagger-ui/**`, `/v3/api-docs/**`,
  `/actuator/health`, 그 외 공개 `/api/v1/**`(관리자 경로 제외).
- 인증 + `ROLE_ADMIN`: `/api/v1/admin/**`.
- `JwtAuthenticationFilter` 가 `UsernamePasswordAuthenticationFilter` 앞에서 토큰 검증.
- 고객(shopper)은 무인증 공개 API를 사용합니다.

---

## 5. 프로젝트 구조

```
backend/
├─ build.gradle / settings.gradle
├─ gradlew / gradlew.bat / gradle/wrapper/gradle-wrapper.properties
└─ src/main
   ├─ java/com/happysuju
   │  ├─ HappysujuApplication.java          # @SpringBootApplication, @MapperScan
   │  ├─ global
   │  │  ├─ config    # SecurityConfig, CorsConfig, WebConfig(prefix), OpenApiConfig
   │  │  ├─ security  # JwtTokenProvider, JwtAuthenticationFilter, JwtProperties
   │  │  ├─ response  # ApiResponse<T>
   │  │  └─ exception # GlobalExceptionHandler, BusinessException, ErrorCode
   │  └─ domain
   │     ├─ admin     # 관리자 인증 예시(controller/service/mapper/dto)
   │     └─ health    # HealthController (GET /api/v1/health)
   └─ resources
      ├─ application.yml / application-prod.yml
      ├─ logback-spring.xml                  # (기존 파일, 로그 설정)
      ├─ db/migration/V1__init.sql           # Flyway 초기 스키마
      └─ mapper/admin/AdminUserMapper.xml    # MyBatis XML
```

> `product/order/live` 등 나머지 도메인은 이후 기능 구현 단계에서 추가됩니다.
