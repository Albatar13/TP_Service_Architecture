package fr.insa.iot.models;

import java.time.LocalDateTime;

import fr.insa.iot.models.dto.WindowEventDTO;
import fr.insa.iot.models.enums.WindowEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "window_event")
public class WindowActuatorEvent {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eventId")
    Integer id;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event")
	private WindowEvent event;
    
    @Column(name="location")
	private String location;
    
    @Column(name="datetime")
	private LocalDateTime datetime;
   
    public WindowActuatorEvent() {
    }

    public WindowActuatorEvent(WindowEvent event, String location,
                               LocalDateTime datetime) {
        this.event = event;
        this.location = location;
        this.datetime = datetime;
    }

    public Integer getId() {
        return id;
    }

    public WindowEvent getEvent() {
        return event;
    }

    public void setEvent(WindowEvent event) {
        this.event = event;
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

	public static WindowActuatorEvent fromDTO(WindowEventDTO dto) {
		// TODO Auto-generated method stub
		return new WindowActuatorEvent(dto.getEvent(), dto.getLocation(), dto.getDatetime());
	}
}
