package ar.uba.fi.ingsoft1.todo_template;

import org.springframework.boot.SpringApplication;

public class TestRoloF5Application {

	public static void main(String[] args) {
		SpringApplication.from(RoloF5Application::main).with(TestcontainersConfiguration.class).run(args);
	}

}
