package com.mehmetselman.sosyaldeneme;

import com.mehmetselman.sosyaldeneme.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class SosyaldenemeApplication {

    @Autowired
    private UserService userService;

    public static void main(String[] args) {
        SpringApplication.run(SosyaldenemeApplication.class, args);
    }

    @PostConstruct
    public void initAdmin() {
        userService.initAdmin();
    }
}
