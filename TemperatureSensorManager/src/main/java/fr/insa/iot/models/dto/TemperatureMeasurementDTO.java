package fr.insa.iot.models.dto;

import java.time.LocalDateTime;

public class TemperatureMeasurementDTO {
	private float valueCelsius;
    
	private String location;
	
    private LocalDateTime datetime;

	public TemperatureMeasurementDTO(float valueCelsius, String location, LocalDateTime datetime) {
		super();
		this.valueCelsius = valueCelsius;
		this.location = location;
		this.datetime = datetime;
	}

	public TemperatureMeasurementDTO(float valueCelsius, String location) {
		super();
		this.valueCelsius = valueCelsius;
		this.location = location;
	}

	public float getValueCelsius() {
		return valueCelsius;
	}

	public void setValueCelsius(float valueCelsius) {
		this.valueCelsius = valueCelsius;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public LocalDateTime getDatetime() {
		return datetime;
	}

	public void setDatetime(LocalDateTime datetime) {
		this.datetime = datetime;
	}
	
	
}
