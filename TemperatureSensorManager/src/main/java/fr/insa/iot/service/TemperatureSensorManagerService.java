package fr.insa.iot.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import fr.insa.iot.models.TemperatureMeasurement;
import fr.insa.iot.repository.TemperatureSensorManagerRepository;

@Service
public class TemperatureSensorManagerService {
	
	@Autowired
	private TemperatureSensorManagerRepository repo;
	
	// Store a measurement
	public TemperatureMeasurement storeMeasurement(TemperatureMeasurement m) {
		return repo.save(m);
	}

    // Retrieve all measurements
    public List<TemperatureMeasurement> getAllMeasurements() {
        return repo.findAll();
    }

    // Retrieve a measurement by its ID
    public Optional<TemperatureMeasurement> getMeasurementById(Integer id) {
        return repo.findById(id);
    }

    // Retrieve measurements by location
    public List<TemperatureMeasurement> getMeasurementsByLocation(String location) {
        return repo.findByLocation(location);
    }

    // Update an existing measurement
    public TemperatureMeasurement updateMeasurement(Integer id, TemperatureMeasurement m) {
        Optional<TemperatureMeasurement> existing = repo.findById(id);

        if (existing.isPresent()) {
            TemperatureMeasurement measurement = existing.get();

            measurement.setValueCelsius(m.getValueCelsius());
            measurement.setLocation(m.getLocation());
            measurement.setDatetime(m.getDatetime());

            return repo.save(measurement);
        }

        return null;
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
