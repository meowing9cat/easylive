package com.easylive.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * gateway 网关启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
public class EasyliveCloudGatewayRunApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyliveCloudGatewayRunApplication.class, args);
    }
}
