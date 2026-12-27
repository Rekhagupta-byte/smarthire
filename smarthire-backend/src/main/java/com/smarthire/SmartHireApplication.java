package com.smarthire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the SmartHire Recruitment & Applicant Tracking System.
 * Located in the root package (com.smarthire) so @SpringBootApplication
 * automatically scans all subpackages (controller, service, repository, entity, etc.).
 */
@SpringBootApplication
public class SmartHireApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartHireApplication.class, args);
    }
}
