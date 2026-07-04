package com.example.smartshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 智慧商品信息管理系统 - 启动类
 *
 * @MapperScan：自动扫描 mapper 包下所有 Mapper 接口，
 *              配合每个 Mapper 接口上的 @Mapper 注解，
 *              彻底解决 IDEA "No beans of type" 红色警告。
 */
@SpringBootApplication
@EnableCaching
@MapperScan("com.example.smartshop.mapper")
public class SmartShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartShopApplication.class, args);
        System.out.println("========================================");
        System.out.println("  智慧商品信息管理系统 启动成功！");
        System.out.println("  访问地址：http://localhost:8080");
        System.out.println("========================================");
    }
}
