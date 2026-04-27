package com.panorama;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PanoramaSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(PanoramaSystemApplication.class, args);
        System.out.println("========================================");
        System.out.println("全景系统后端启动成功!");
        System.out.println("从Python FastAPI迁移到Java Spring Boot");
        System.out.println("访问地址: http://localhost:8000");
        System.out.println("========================================");
    }
}
