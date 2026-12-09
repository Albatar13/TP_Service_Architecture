
package fr.insa.iot.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.insa.iot.models.TemperatureMeasurement;
import fr.insa.iot.models.enums.SensorType;
import fr.insa.iot.repository.TemperatureSensorManagerRepository;

@Service
public class TemperatureSensorManagerService {

    private final TemperatureSensorManagerRepository repo;

    public TemperatureSensorManagerService(
            TemperatureSensorManagerRepository repo) {
        this.repo = repo;
    }

    // Store a measurement
    public TemperatureMeasurement storeMeasurement(
            TemperatureMeasurement m) {
        return repo.save(m);
    }

    // Retrieve all measurements
    public List<TemperatureMeasurement> getAllMeasurements() {
        return repo.findAll();
    }

    // Retrieve a measurement by ID
    public Optional<TemperatureMeasurement> getMeasurementById(
            Integer id) {
        return repo.findById(id);
    }

    // Retrieve measurements by location
    public List<TemperatureMeasurement> getMeasurementsByLocation(
            String location) {
        return repo.findByLocation(location);
    }

    // Retrieve measurements by sensor type (INDOOR or OUTDOOR)
    public List<TemperatureMeasurement> getMeasurementsByType(
            SensorType type) {
        return repo.findByType(type);
    }

    // Retrieve only indoor measurements
    public List<TemperatureMeasurement> getIndoorMeasurements() {
        return repo.findByType(SensorType.INDOOR);
    }

    // Retrieve only outdoor measurements
    public List<TemperatureMeasurement> getOutdoorMeasurements() {
        return repo.findByType(SensorType.OUTDOOR);
    }

    // Update an existing measurement
    public TemperatureMeasurement updateMeasurement(
            Integer id, TemperatureMeasurement m) {

        Optional<TemperatureMeasurement> existing =
                repo.findById(id);

        if (existing.isEmpty()) {
            return null;
        }

        TemperatureMeasurement measurement = existing.get();

        measurement.setValueCelsius(m.getValueCelsius());
        measurement.setLocation(m.getLocation());
        measurement.setDatetime(m.getDatetime());
        measurement.setType(m.getType());

        return repo.save(measurement);
    }

    // Delete a measurement by ID
    public void deleteMeasurement(Integer id) {
        repo.deleteById(id);
    }

    // Delete all measurements
    public void deleteAllMeasurements() {
        repo.deleteAll();
    }
}
