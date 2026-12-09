package fr.insa.iot.models;

import java.time.LocalDateTime;

import fr.insa.iot.models.dto.TemperatureMeasurementDTO;
import fr.insa.iot.models.enums.SensorType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
    
    @Column(name="location", nullable=true)
	private String location;
    
    @Column(name="datetime")
	private LocalDateTime datetime;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "sensor_type")
	private SensorType type;
	
	public TemperatureMeasurement(float valueCelsius, String location, LocalDateTime datetime, SensorType type) {
		super();
		this.valueCelsius = valueCelsius;
		this.location = location;
		this.datetime = datetime;
		this.type = type;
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
	
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public SensorType getType() {
		return type;
	}

	public void setType(SensorType type) {
		this.type = type;
	}

	public static TemperatureMeasurement fromDTO(TemperatureMeasurementDTO dto) {
	    if (dto.getType() == SensorType.INDOOR &&
	            (dto.getLocation() == null ||
	             dto.getLocation().isBlank())) {
	        throw new IllegalArgumentException(
	                "Indoor measurements require a location");
	    }

	    if (dto.getType() == SensorType.OUTDOOR) {
	        dto.setLocation(null);
	    }

	    return new TemperatureMeasurement(
	            dto.getValueCelsius(),
	            dto.getLocation(),
	            dto.getDatetime(),
	            dto.getType());
	}

 }
