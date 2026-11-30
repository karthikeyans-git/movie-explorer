package com.movieexplorer.movieexplorerapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MoveExplorerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoveExplorerApplication.class, args);
    }

}
