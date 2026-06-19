package com.aiplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.aiplatform.**.mapper")
public class AiDevPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiDevPlatformApplication.class, args);
    }
}
