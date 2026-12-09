
package fr.insa.iot.service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import fr.insa.iot.models.dto.TemperatureMeasurementDTO;
import fr.insa.iot.models.dto.WindowEventDTO;
import fr.insa.iot.models.enums.SensorType;
import fr.insa.iot.models.enums.WindowEvent;

@Service
public class IoTSystemService {

    private final RestClient restClient;

    @Value("${iot.temperature-manager.service-id}")
    private String temperatureManager;

    @Value("${iot.window-manager.service-id}")
    private String windowManager;

    @Value("${iot.temperature-manager.callback}")
    private String temperatureCallback;

    @Value("${iot.window-manager.callback}")
    private String windowCallback;

    // Latest outdoor temperature
    private volatile Float outdoorTemperature;

    // Latest indoor temperature for each room
    private final Map<String, Float> indoorTemperatures =
            new ConcurrentHashMap<>();

    // Current window state for each room
    private final Map<String, Boolean> windowStates =
            new ConcurrentHashMap<>();

    public IoTSystemService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    
    public void subscribeToManagers() {

        subscribeToTemperatureManager();
        subscribeToWindowManager();
    }

    private void subscribeToTemperatureManager() {

        restClient.post()
                .uri("http://" + temperatureManager
                        + "/api/subscribe/all?url={url}",
                        temperatureCallback)
                .retrieve()
                .toBodilessEntity();

        System.out.println(
                "Subscribed to Temperature Sensor Manager");
    }

    private void subscribeToWindowManager() {

        restClient.post()
                .uri("http://" + windowManager
                        + "/api/subscribe/all?url={url}",
                        windowCallback)
                .retrieve()
                .toBodilessEntity();

        System.out.println(
                "Subscribed to Window Actuator Manager");
    }


    public void receiveMeasurement(TemperatureMeasurementDTO dto) {

        if (dto.getType() == null) {
            return;
        }

        if (dto.getType() == SensorType.OUTDOOR) {

            outdoorTemperature = dto.getValueCelsius();

            System.out.println(
                    "New outdoor temperature: "
                    + outdoorTemperature + "°C");

            // Reevaluate every room
            for (String location : indoorTemperatures.keySet()) {
                evaluateWindow(location);
            }

        } else if (dto.getType() == SensorType.INDOOR) {

            if (dto.getLocation() == null ||
                    dto.getLocation().isBlank()) {
                return;
            }

            indoorTemperatures.put(
                    dto.getLocation(),
                    dto.getValueCelsius());

            System.out.println(
                    "New indoor temperature at "
                    + dto.getLocation() + ": "
                    + dto.getValueCelsius() + "°C");

            evaluateWindow(dto.getLocation());
        }
    }

    
    public void receiveWindowEvent(WindowEventDTO dto) {

        if (dto.getLocation() == null ||
                dto.getLocation().isBlank() ||
                dto.getEvent() == null) {
            return;
        }

        boolean opened = dto.getEvent() == WindowEvent.OPENED;

        windowStates.put(dto.getLocation(), opened);

        System.out.println(
                "Window at " + dto.getLocation()
                + " is now " + (opened ? "OPEN" : "CLOSED"));

        // Reevaluate after receiving a window event
        evaluateWindow(dto.getLocation());
    }


    private void evaluateWindow(String location) {

        Float indoor = indoorTemperatures.get(location);
        Float outdoor = outdoorTemperature;

        // Cannot make a decision without both measurements
        if (indoor == null || outdoor == null) {
            return;
        }

        boolean windowOpened =
                windowStates.getOrDefault(location, false);

        boolean conditionsMet =
                outdoor >= 18.0f
                && outdoor <= 27.0f
                && outdoor < indoor;

        if (conditionsMet && !windowOpened) {

            System.out.println(
                    "Opening window at " + location);

            publishWindowEvent(location, WindowEvent.OPENED);

        } else if (!conditionsMet && windowOpened) {

            System.out.println(
                    "Closing window at " + location);

            publishWindowEvent(location, WindowEvent.CLOSED);
        }
    }

    private void publishWindowEvent(
            String location, WindowEvent event) {

        WindowEventDTO dto = new WindowEventDTO();

        dto.setLocation(location);
        dto.setEvent(event);

        // Update local state to avoid duplicate commands
        // while waiting for the manager notification.
        boolean previousState =
                windowStates.getOrDefault(location, false);

        windowStates.put(
                location, event == WindowEvent.OPENED);

        try {

            restClient.post()
                    .uri("http://" + windowManager
                            + "/api/publish-event")
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();

            System.out.println(
                    "Published " + event + " event for " + location);

        } catch (RestClientException e) {

            // Restore previous state if the command failed
            windowStates.put(location, previousState);

            System.err.println(
                    "Failed to publish window event: "
                    + e.getMessage());
        }
    }



    public Float getOutdoorTemperature() {
        return outdoorTemperature;
    }

    public Map<String, Float> getIndoorTemperatures() {
        return Map.copyOf(indoorTemperatures);
    }

    public Map<String, Boolean> getWindowStates() {
        return Map.copyOf(windowStates);
    }
}
