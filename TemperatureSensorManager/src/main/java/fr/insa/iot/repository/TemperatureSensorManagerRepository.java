package fr.insa.iot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.insa.iot.models.TemperatureMeasurement;
import fr.insa.iot.models.enums.SensorType;

@Repository
public interface TemperatureSensorManagerRepository extends JpaRepository<TemperatureMeasurement, Integer>{

	List<TemperatureMeasurement> findByLocation(String location);
    List<TemperatureMeasurement> findByType(SensorType type);

}
