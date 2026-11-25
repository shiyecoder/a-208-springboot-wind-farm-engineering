package com.windpower;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 风电场建设工程进度管理平台 - 启动类
 */
@SpringBootApplication
@MapperScan("com.windpower.mapper")
public class WindPowerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WindPowerApplication.class, args);
        System.out.println("====== 风电场建设工程进度管理平台启动成功 ======");
    }
}
