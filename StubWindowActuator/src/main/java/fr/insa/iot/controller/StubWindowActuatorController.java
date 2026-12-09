
package fr.insa.iot.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import fr.insa.iot.models.dto.WindowEventDTO;
import fr.insa.iot.models.enums.WindowEvent;
import fr.insa.iot.service.StubWindowActuatorService;

@RestController
@RequestMapping("/api")
public class StubWindowActuatorController {

    private final StubWindowActuatorService service;

    private final RestClient restClient;

    @Value("${actuator.manager.service-id}")
    private String manager_id;

    @Value("${actuator.callback}")
    private String callback;


public StubWindowActuatorController(
        StubWindowActuatorService service,
        RestClient.Builder restClientBuilder) {

    this.service = service;
    this.restClient = restClientBuilder.build();
}
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        System.out.println("Stub actuator starting...");

        subscribe(this.service.getLocation());
    }
    
    // Subscribe this actuator to events from a location.
    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(
            @RequestParam String location) {

        try {
            restClient.post()
                    .uri(manager_id + "/subscribe?location={location}&url={url}",
                            location, callback)
                    .retrieve()
                    .toBodilessEntity();

            return ResponseEntity.ok(
                    "Successfully subscribed to " + location);

        } catch (RestClientException e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to subscribe: " + e.getMessage());
        }
    }

    // Subscribe this actuator to all locations.
    @PostMapping("/subscribe/all")
    public ResponseEntity<String> subscribeToAll() {

        try {
            restClient.post()
                    .uri(manager_id + "/subscribe/all?url={url}",
                            callback)
                    .retrieve()
                    .toBodilessEntity();

            return ResponseEntity.ok(
                    "Successfully subscribed to all locations");

        } catch (RestClientException e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to subscribe: " + e.getMessage());
        }
    }

    // Receive notifications from the Window Actuator Manager.
    @PostMapping("/event")
    public ResponseEntity<String> receiveEvent(
            @RequestBody WindowEventDTO dto) {

        if (dto.getEvent() == null ||
                dto.getLocation() == null ||
                dto.getLocation().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Invalid window event");
        }

        if (dto.getEvent() == WindowEvent.OPENED) {
            service.openWindow();

            return ResponseEntity.ok(
                    "Window opened at " + dto.getLocation());
        }

        if (dto.getEvent() == WindowEvent.CLOSED) {
            service.closeWindow();

            return ResponseEntity.ok(
                    "Window closed at " + dto.getLocation());
        }

        return ResponseEntity.badRequest()
                .body("Unsupported window event");
    }
}
