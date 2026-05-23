package com.wolfrasoft.tuneheaven;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class TuneheavenApplication {

	public static void main(String[] args) {
		SpringApplication.run(TuneheavenApplication.class, args);
	}

}
