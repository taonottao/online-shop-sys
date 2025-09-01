package com.ecommerce.payment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 支付服务启动类
 * 提供支付订单创建、状态查询、回调处理、退款等功能
 * 支持支付宝、微信支付等多种支付方式
 * 
 * @author ecommerce
 * @since 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.ecommerce.common.feign")
@MapperScan("com.ecommerce.payment.mapper")
@ComponentScan(basePackages = {
    "com.ecommerce.payment",
    "com.ecommerce.common.config",
    "com.ecommerce.common.exception",
    "com.ecommerce.common.utils"
})
@EnableTransactionManagement
@EnableAsync
@EnableScheduling
public class PaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
        System.out.println("");
        System.out.println("  ____                                  _   ");
        System.out.println(" |  _ \\ __ _ _   _ _ __ ___   ___ _ __ | |_ ");
        System.out.println(" | |_) / _` | | | | '_ ` _ \\ / _ \\ '_ \\| __|");
        System.out.println(" |  __/ (_| | |_| | | | | | |  __/ | | | |_ ");
        System.out.println(" |_|   \\__,_|\\__, |_| |_| |_|\\___|_| |_|\\__|");
        System.out.println("              |___/                          ");
        System.out.println("");
        System.out.println("支付服务启动成功！");
        System.out.println("Swagger文档地址: http://localhost:8083/payment/swagger-ui.html");
        System.out.println("健康检查地址: http://localhost:8083/payment/actuator/health");
    }

}