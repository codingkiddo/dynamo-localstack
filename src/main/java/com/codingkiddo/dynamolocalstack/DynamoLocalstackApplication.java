package com.codingkiddo.dynamolocalstack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DynamoLocalstackApplication {

	public static void main(String[] args) {
		SpringApplication.run(DynamoLocalstackApplication.class, args);
	}

}
