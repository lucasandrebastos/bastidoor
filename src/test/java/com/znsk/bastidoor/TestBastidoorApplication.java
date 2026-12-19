package com.znsk.bastidoor;

import org.springframework.boot.SpringApplication;

public class TestBastidoorApplication {

	public static void main(String[] args) {
		SpringApplication.from(BastidoorApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
