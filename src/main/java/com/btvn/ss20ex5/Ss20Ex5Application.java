package com.btvn.ss20ex5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ss20Ex5Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss20Ex5Application.class, args);
    }

}
