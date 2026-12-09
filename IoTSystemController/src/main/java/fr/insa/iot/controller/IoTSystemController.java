
package fr.insa.iot.controller;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import fr.insa.iot.models.dto.TemperatureMeasurementDTO;
import fr.insa.iot.models.dto.WindowEventDTO;
import fr.insa.iot.service.IoTSystemService;

@RestController
@RequestMapping("/api")
public class IoTSystemController {

    private final IoTSystemService service;

    public IoTSystemController(IoTSystemService service) {
        this.service = service;
    }

    // Subscribe to both managers when the application starts
    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {

        System.out.println("IoT System Manager starting...");

        try {
            service.subscribeToManagers();

        } catch (Exception e) {
            System.err.println(
                    "Failed to subscribe to managers: "
                    + e.getMessage());
        }
    }

    // Receive temperature measurements
    @PostMapping("/temperature")
    public ResponseEntity<String> receiveTemperature(
            @RequestBody TemperatureMeasurementDTO dto) {

        service.receiveMeasurement(dto);

        return ResponseEntity.ok(
                "Temperature measurement received");
    }

    // Receive window events
    @PostMapping("/window-event")
    public ResponseEntity<String> receiveWindowEvent(
            @RequestBody WindowEventDTO dto) {

        service.receiveWindowEvent(dto);

        return ResponseEntity.ok(
                "Window event received");
    }

    // Monitor current system state
    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {

        return ResponseEntity.ok(
                java.util.Map.of(
                        "outdoorTemperature",
                        service.getOutdoorTemperature() == null
                                ? "UNKNOWN"
                                : service.getOutdoorTemperature(),
                        "indoorTemperatures",
                        service.getIndoorTemperatures(),
                        "windowStates",
                        service.getWindowStates()
                )
        );
    }
}
