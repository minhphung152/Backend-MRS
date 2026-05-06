package com.fa.training.medreminder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MedicationReminderApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicationReminderApplication.class, args);
	}

}
