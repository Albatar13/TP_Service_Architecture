package fr.insa.iot.controller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import fr.insa.iot.models.TemperatureMeasurement;
import fr.insa.iot.models.dto.TemperatureMeasurementDTO;
import fr.insa.iot.models.enums.SensorType;
import fr.insa.iot.service.TemperatureSensorManagerService;

@RestController	
@RequestMapping("/api")
public class TemperatureSensorManagerController {
	
	private TemperatureSensorManagerService service;
	
    private final Map<String, Set<String>> subscribers;
	
    private final RestClient restClient = RestClient.create();
	
    public TemperatureSensorManagerController(
            TemperatureSensorManagerService service) {

        this.service = service;
        this.subscribers = new HashMap<>();
    }

    // Subscribe to a specific location
    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribeToMeasurement(
            @RequestParam String location,
            @RequestParam String url) {

        if (!isAllowedSubscriberUrl(url)) {
            return ResponseEntity.badRequest()
                    .body("Invalid or unauthorized URL");
        }

        subscribers
                .computeIfAbsent(location, k -> new HashSet<>())
                .add(url);

        return ResponseEntity.ok(
                "Successfully subscribed to " + location);
    }
    
    // Subscribe to all locations
    @PostMapping("/subscribe/all")
    public ResponseEntity<String> subscribeToAllLocations(
            @RequestParam String url) {

        if (!isAllowedSubscriberUrl(url)) {
            return ResponseEntity.badRequest()
                    .body("Invalid or unauthorized URL");
        }

        subscribers
                .computeIfAbsent("*", k -> new HashSet<>())
                .add(url);

        return ResponseEntity.ok(
                "Successfully subscribed to all locations");
    }
    
    // Unsubscribe from a specific location
    @DeleteMapping("/unsubscribe")
    public ResponseEntity<String> unsubscribeFromMeasurement(
            @RequestParam String location,
            @RequestParam String url) {

        Set<String> urls = subscribers.get(location);

        if (urls == null || !urls.remove(url)) {
            return ResponseEntity.notFound().build();
        }

        // Remove location if it has no more subscribers
        if (urls.isEmpty()) {
            subscribers.remove(location);
        }

        return ResponseEntity.ok(
                "Successfully unsubscribed from " + location);
    }

    @DeleteMapping("/unsubscribe/all")
    public ResponseEntity<String> unsubscribeFromAllLocations(
            @RequestParam String url) {

        Set<String> urls = subscribers.get("*");

        if (urls == null || !urls.remove(url)) {
            return ResponseEntity.notFound().build();
        }

        if (urls.isEmpty()) {
            subscribers.remove("*");
        }

        return ResponseEntity.ok(
                "Successfully unsubscribed from all locations");
    }
    
    // Receive and publish a new measurement
    @PostMapping("/publish-measurement")
    public ResponseEntity<String> publishMeasurement(
            @RequestBody TemperatureMeasurementDTO dto) {

        TemperatureMeasurement measurement =
                TemperatureMeasurement.fromDTO(dto);

        service.storeMeasurement(measurement);

        // Notify only subscribers interested in this location
        notifySubscribers(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Measurement stored successfully");
    }

    // Notify subscribers of a specific location
    private void notifySubscribers(TemperatureMeasurementDTO dto) {

        Set<String> urls = new HashSet<>();

        // Subscribers interested in this location
        if (dto.getLocation() != null) {
            urls.addAll(
                    subscribers.getOrDefault(
                            dto.getLocation(), Set.of())
            );
        }

        // Subscribers interested in all measurements
        urls.addAll(
                subscribers.getOrDefault("*", Set.of())
        );

        for (String url : urls) {
            try {
                restClient.post()
                        .uri(url)
                        .body(dto)
                        .retrieve()
                        .toBodilessEntity();

            } catch (RestClientException e) {
                System.err.println(
                        "Failed to notify subscriber: " + url);
            }
        }
    }

    // Temporary validation: implement a trusted-host allowlist
    private boolean isAllowedSubscriberUrl(String url) {
        return true;
    }
    
    // Get all measurements
    @GetMapping("/measurements")
    public List<TemperatureMeasurement> getAllMeasurements() {
        return service.getAllMeasurements();
    }

    // Get measurement by ID
    @GetMapping("/measurements/{id}")
    public ResponseEntity<TemperatureMeasurement> getMeasurementById(
            @PathVariable Integer id) {

        Optional<TemperatureMeasurement> measurement =
                service.getMeasurementById(id);

        return measurement.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get measurements by location
    @GetMapping("/measurements/location/{location}")
    public List<TemperatureMeasurement> getMeasurementsByLocation(
            @PathVariable String location) {

        return service.getMeasurementsByLocation(location);
    }

    @GetMapping("/measurements/type/{type}")
    public List<TemperatureMeasurement> getMeasurementsByType(
            @PathVariable SensorType type) {

        return service.getMeasurementsByType(type);
    }
    
    @GetMapping("/measurements/indoor")
    public List<TemperatureMeasurement> getIndoorMeasurements() {
        return service.getIndoorMeasurements();
    }
 
    @GetMapping("/measurements/outdoor")
    public List<TemperatureMeasurement> getOutdoorMeasurements() {
        return service.getOutdoorMeasurements();
    }
    
    // Update a measurement
    @PutMapping("/measurements/{id}")
    public ResponseEntity<TemperatureMeasurement> updateMeasurement(
            @PathVariable Integer id,
            @RequestBody TemperatureMeasurementDTO dto) {

        TemperatureMeasurement measurement =
                TemperatureMeasurement.fromDTO(dto);

        TemperatureMeasurement updated =
                service.updateMeasurement(id, measurement);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // Delete a measurement
    @DeleteMapping("/measurements/{id}")
    public ResponseEntity<Void> deleteMeasurement(
            @PathVariable Integer id) {

        if (service.getMeasurementById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteMeasurement(id);

        return ResponseEntity.noContent().build();
    }

    // Delete all measurements
    @DeleteMapping("/measurements")
    public ResponseEntity<Void> deleteAllMeasurements() {

        service.deleteAllMeasurements();

        return ResponseEntity.noContent().build();
    }
}

