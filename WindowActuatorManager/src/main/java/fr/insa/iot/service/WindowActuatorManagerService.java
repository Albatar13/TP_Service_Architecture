package fr.insa.iot.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.insa.iot.models.WindowActuatorEvent;
import fr.insa.iot.models.enums.WindowEvent;
import fr.insa.iot.repository.WindowActuatorManagerRepository;

@Service
public class WindowActuatorManagerService {

		WindowActuatorManagerRepository repo;
		
	    public WindowActuatorManagerService(
	            WindowActuatorManagerRepository repo) {
	        this.repo = repo;
	    }

	    // Store a new window event
	    public WindowActuatorEvent storeEvent(WindowActuatorEvent event) {
	        return repo.save(event);
	    }

	    // Retrieve all events
	    public List<WindowActuatorEvent> getAllEvents() {
	        return repo.findAll();
	    }

	    // Retrieve an event by ID
	    public Optional<WindowActuatorEvent> getEventById(Integer id) {
	        return repo.findById(id);
	    }

	    // Retrieve events by location
	    public List<WindowActuatorEvent> getEventsByLocation(String location) {
	        return repo.findByLocation(location);
	    }

	    // Retrieve events by type (OPENED or CLOSED)
	    public List<WindowActuatorEvent> getEventsByType(WindowEvent event) {
	        return repo.findByEvent(event);
	    }

	    // Retrieve events by location and type
	    public List<WindowActuatorEvent> getEventsByLocationAndType(
	            String location, WindowEvent event) {
	        return repo.findByLocationAndEvent(location, event);
	    }

	    // Update an existing event
	    public WindowActuatorEvent updateEvent(
	            Integer id, WindowActuatorEvent event) {

	        Optional<WindowActuatorEvent> existing = repo.findById(id);

	        if (existing.isEmpty()) {
	            return null;
	        }

	        WindowActuatorEvent current = existing.get();

	        current.setEvent(event.getEvent());
	        current.setLocation(event.getLocation());
	        current.setDatetime(event.getDatetime());

	        return repo.save(current);
	    }

	    // Delete an event by ID
	    public void deleteEvent(Integer id) {
	        repo.deleteById(id);
	    }

	    // Delete all events
	    public void deleteAllEvents() {
	        repo.deleteAll();
	    }
}
