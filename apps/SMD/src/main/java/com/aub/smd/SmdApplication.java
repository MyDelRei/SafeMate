package com.aub.smd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SMD (SafeMate Back Office) entry point: starts Spring Boot.
 * <p>
 * Every feature lives in a module under {@code com.aub.smd} (CLAUDE.md §4). This class stays alone in the
 * root package.
 */
@SpringBootApplication
public class SmdApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmdApplication.class, args);
    }
}
