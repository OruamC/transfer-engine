package com.oruam.transferengine;

import org.springframework.boot.SpringApplication;

public class TestTransferengineApplication {

	public static void main(String[] args) {
		SpringApplication.from(TransferengineApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
