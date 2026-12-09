package fr.insa.iot.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StubWindowActuatorService {

    @Value("${actuator.location}")
    private String location;
    
    private boolean windowOpened = false;


    public void openWindow() {
    	if (!windowOpened) {
    		windowOpened = true;
    		System.out.format("Window at location %s opened!\n", location);
    	}
    }
    
    public void  closeWindow() {
    	if (windowOpened) {
    		windowOpened = false;
    		System.out.format("Window at location %s closed!\n", location);
    	}
    }

	public String getLocation() {
		return location;
	}

	public boolean isWindowOpened() {
		return windowOpened;
	}
    
    
}
