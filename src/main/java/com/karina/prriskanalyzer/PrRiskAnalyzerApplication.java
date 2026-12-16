package com.karina.prriskanalyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PrRiskAnalyzerApplication {

	public static void main(String[] args) {

	    SpringApplication.run(PrRiskAnalyzerApplication.class, args);
	}


}
