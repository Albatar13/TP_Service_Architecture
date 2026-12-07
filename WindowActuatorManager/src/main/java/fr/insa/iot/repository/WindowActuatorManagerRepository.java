package fr.insa.iot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.insa.iot.models.WindowActuatorEvent;
import fr.insa.iot.models.enums.WindowEvent;

@Repository
public interface WindowActuatorManagerRepository extends JpaRepository<WindowActuatorEvent, Integer>{
    List<WindowActuatorEvent> findByLocation(String location);

    List<WindowActuatorEvent> findByEvent(WindowEvent event);

    List<WindowActuatorEvent> findByLocationAndEvent(
            String location, WindowEvent event);
}
