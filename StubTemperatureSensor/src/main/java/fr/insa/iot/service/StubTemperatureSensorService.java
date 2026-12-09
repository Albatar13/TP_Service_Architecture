package fr.insa.iot.service;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import fr.insa.iot.models.TemperatureMeasurementDTO;

@Component
public class StubTemperatureSensorService {
    private final RestClient restClient;
    private final Random random = new Random();

    @Value("${actuator.manager.service-id}")
    private String manager_id;

    private static final String LOCATION = "Room 101";

    public StubTemperatureSensorService(RestClient.Builder restClientBuilder) {
    	this.restClient = restClientBuilder.build();
    }
    
    // Execute every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void sendMeasurement() {

        // Generate a random temperature between 15 and 30°C
        float temperature = 15 + random.nextFloat() * 15;

        TemperatureMeasurementDTO measurement =
                new TemperatureMeasurementDTO(
                        temperature,
                        LOCATION,
                        LocalDateTime.now()
                );

        try {
            restClient.post()
                    .uri(manager_id + "/publish-measurement")
                    .body(measurement)
                    .retrieve()
                    .toBodilessEntity();

            System.out.println(
                    "Temperature sent: " + temperature + "°C"
            );

        } catch (Exception e) {
            System.err.println(
                    "Failed to send temperature: " + e.getMessage()
            );
        }
    }
}
