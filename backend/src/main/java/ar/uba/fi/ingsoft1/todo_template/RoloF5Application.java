package ar.uba.fi.ingsoft1.todo_template;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class RoloF5Application {
	public static void main(String[] args) {
		SpringApplication.run(RoloF5Application.class, args);
	}
}
