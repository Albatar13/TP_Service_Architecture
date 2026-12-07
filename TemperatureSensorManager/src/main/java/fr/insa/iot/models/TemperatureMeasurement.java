package fr.insa.iot.models;

import java.time.LocalDateTime;

import fr.insa.iot.models.dto.TemperatureMeasurementDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "temperature_measurement")
public class TemperatureMeasurement {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "measurementId")
    private Integer id;
    
    @Column(name="valueCelsius")
	private float valueCelsius;
    
    @Column(name="location")
	private String location;
    
    @Column(name="datetime")
	private LocalDateTime datetime;
	
	public TemperatureMeasurement(float valueCelsius, String location, LocalDateTime datetime) {
		super();
		this.valueCelsius = valueCelsius;
		this.location = location;
		this.datetime = datetime;
	}
	
	
	public TemperatureMeasurement(float valueCelsius, String location) {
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
	
	public static TemperatureMeasurement fromDTO(TemperatureMeasurementDTO dto) {
		return new TemperatureMeasurement(dto.getValueCelsius(), dto.getLocation(), dto.getDatetime());
	}
 }
