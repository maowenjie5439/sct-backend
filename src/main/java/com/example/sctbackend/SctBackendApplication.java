package com.example.sctbackend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 预付费教育合约后端服务 - 启动类
 * 
 * @author SCT Team
 * @version 1.0.0
 */
@Slf4j
@SpringBootApplication
public class SctBackendApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SctBackendApplication.class, args);
        log.info("========================================");
        log.info("SCT 后端服务已启动");
        log.info("API 端口: 8080");
        log.info("链: Conflux eSpace");
        log.info("========================================");
    }
}
