/* =====================================================================
   V2 — 기초 세팅(시드) 데이터
   ---------------------------------------------------------------------
   - 테스트용 관리자 계정 1건.
   - password_hash 는 BCrypt 해시(원문: 1234). 로그인 식별자는 이메일.
     로그인: POST /api/v1/admin/auth/login
             { "email": "admin@1234.com", "password": "1234" }
   - email 이 유니크(uq_admin_user_email)라, 이미 있으면 무시한다.
   ===================================================================== */

INSERT INTO admin_user (email, password_hash, name)
VALUES ('admin@1234.com',
        '$2a$10$HWOyDLkibuPkMexLBUk8h.gZCUNxGgCx5bW5SDWKwwLEROXns10oe',
        '관리자')
ON CONFLICT (email) DO NOTHING;
