package fr.insa.iot.StubTemperatureSensor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StubWindowActuatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(StubWindowActuatorApplication.class, args);
	}

}
