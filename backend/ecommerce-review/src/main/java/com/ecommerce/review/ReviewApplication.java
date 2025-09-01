package com.ecommerce.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 评价服务启动类
 * 提供商品评价、评分、评论管理等功能
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class ReviewApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ReviewApplication.class, args);
    }
}