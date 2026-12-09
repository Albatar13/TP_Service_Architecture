package fr.insa.iot.models.dto;

import java.time.LocalDateTime;

import fr.insa.iot.models.enums.WindowEvent;

public class WindowEventDTO {

    private WindowEvent event;
    private String location;
    private LocalDateTime datetime;

    public WindowEventDTO() {
    }

    public WindowEventDTO(
            WindowEvent event,
            String location,
            LocalDateTime datetime) {
        this.event = event;
        this.location = location;
        this.datetime = datetime;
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
}