
package fr.insa.iot.controller;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import fr.insa.iot.models.WindowActuatorEvent;
import fr.insa.iot.models.dto.WindowEventDTO;
import fr.insa.iot.models.enums.WindowEvent;
import fr.insa.iot.service.WindowActuatorManagerService;

@RestController
@RequestMapping("/api")
public class WindowActuatorManagerController {

    private final WindowActuatorManagerService service;

    // Location -> Set of subscriber URLs
    private final Map<String, Set<String>> subscribers;

    private final RestClient restClient = RestClient.create();

    public WindowActuatorManagerController(
            WindowActuatorManagerService service) {

        this.service = service;
        this.subscribers = new HashMap<>();
    }

    // Subscribe to a specific location
    @PostMapping("/subscribe")
    public ResponseEntity<String> subscribe(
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
                "Subscribed to window events from " + location);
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
                "Subscribed to all window events");
    }

    // Unsubscribe from a specific location
    @DeleteMapping("/unsubscribe")
    public ResponseEntity<String> unsubscribe(
            @RequestParam String location,
            @RequestParam String url) {

        Set<String> urls = subscribers.get(location);

        if (urls == null || !urls.remove(url)) {
            return ResponseEntity.notFound().build();
        }

        if (urls.isEmpty()) {
            subscribers.remove(location);
        }

        return ResponseEntity.ok(
                "Unsubscribed from " + location);
    }

    // Unsubscribe from all locations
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
                "Unsubscribed from all locations");
    }

    @PostMapping("/publish-event")
    public ResponseEntity<WindowActuatorEvent> publishEvent(
            @RequestBody WindowEventDTO dto) {

        if (dto.getEvent() == null || dto.getLocation() == null
                || dto.getLocation().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        WindowActuatorEvent event =
                WindowActuatorEvent.fromDTO(dto);

        WindowActuatorEvent saved =
                service.storeEvent(event);

        // Notify subscribers after storing the event
        notifySubscribers(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(saved);
    }

    // Notify subscribers of a specific location
    private void notifySubscribers(WindowEventDTO dto) {

        Set<String> urls = new HashSet<>();

        // Location-specific subscribers
        urls.addAll(
                subscribers.getOrDefault(
                        dto.getLocation(), Set.of())
        );

        // Global subscribers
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

    // Replace with a trusted-host allowlist
    private boolean isAllowedSubscriberUrl(String url) {
        return true;
    }

    // Get all events
    @GetMapping("/events")
    public List<WindowActuatorEvent> getAllEvents() {
        return service.getAllEvents();
    }

    // Get event by ID
    @GetMapping("/events/{id}")
    public ResponseEntity<WindowActuatorEvent> getEventById(
            @PathVariable Integer id) {

        Optional<WindowActuatorEvent> event =
                service.getEventById(id);

        return event.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get events by location
    @GetMapping("/events/location/{location}")
    public List<WindowActuatorEvent> getEventsByLocation(
            @PathVariable String location) {

        return service.getEventsByLocation(location);
    }

    // Get events by type (OPENED or CLOSED)
    @GetMapping("/events/type/{eventType}")
    public ResponseEntity<List<WindowActuatorEvent>> getEventsByType(
            @PathVariable WindowEvent eventType) {

        return ResponseEntity.ok(
                service.getEventsByType(eventType));
    }

    // Get events by location and type
    @GetMapping("/events/location/{location}/type/{eventType}")
    public List<WindowActuatorEvent> getEventsByLocationAndType(
            @PathVariable String location,
            @PathVariable WindowEvent eventType) {

        return service.getEventsByLocationAndType(
                location, eventType);
    }

    @PutMapping("/events/{id}")
    public ResponseEntity<WindowActuatorEvent> updateEvent(
            @PathVariable Integer id,
            @RequestBody WindowEventDTO dto) {

        WindowActuatorEvent event =
                WindowActuatorEvent.fromDTO(dto);

        WindowActuatorEvent updated =
                service.updateEvent(id, event);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // Delete event by ID
    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable Integer id) {

        if (service.getEventById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        service.deleteEvent(id);

        return ResponseEntity.noContent().build();
    }

    // Delete all events
    @DeleteMapping("/events")
    public ResponseEntity<Void> deleteAllEvents() {

        service.deleteAllEvents();

        return ResponseEntity.noContent().build();
    }
}
