package io.github.almondshin.errorguide;

import org.springframework.boot.SpringApplication;

public class TestPaymentErrorGuideApplication {

	public static void main(String[] args) {
		SpringApplication.from(PaymentErrorGuideApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
