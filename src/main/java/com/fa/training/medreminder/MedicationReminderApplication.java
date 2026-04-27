package com.fa.training.medreminder;

import com.fa.training.medreminder.repository.GenericRepositoryImpl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(repositoryBaseClass = GenericRepositoryImpl.class)
public class MedicationReminderApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicationReminderApplication.class, args);
	}

}
