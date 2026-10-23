
package com.healshare.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealshareBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(HealshareBackendApplication.class, args);
	}

}
