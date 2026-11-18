package com.easylive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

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
