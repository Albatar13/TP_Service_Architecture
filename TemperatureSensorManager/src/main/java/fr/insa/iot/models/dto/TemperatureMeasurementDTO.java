package fr.insa.iot.models.dto;

import java.time.LocalDateTime;

import fr.insa.iot.models.enums.SensorType;

public class TemperatureMeasurementDTO {
	private float valueCelsius;
    
	private String location;
	
    private LocalDateTime datetime;
    
    private SensorType type;

	public TemperatureMeasurementDTO(float valueCelsius, String location, LocalDateTime datetime, SensorType type) {
		super();
		this.valueCelsius = valueCelsius;
		this.location = location;
		this.datetime = datetime;
		this.type = type;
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

	public SensorType getType() {
		return type;
	}

	public void setType(SensorType type) {
		this.type = type;
	}
	
	
}
