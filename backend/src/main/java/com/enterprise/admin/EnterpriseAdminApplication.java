package com.enterprise.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 应用启动类。
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.enterprise.admin.mapper")
public class EnterpriseAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnterpriseAdminApplication.class, args);
    }

}
