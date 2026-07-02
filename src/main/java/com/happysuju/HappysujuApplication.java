package com.happysuju;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.happysuju.domain.**.mapper")
public class HappysujuApplication {

    public static void main(String[] args) {
        SpringApplication.run(HappysujuApplication.class, args);
    }
}
