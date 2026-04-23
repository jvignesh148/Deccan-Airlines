package com.airline.dto.response;

import lombok.*;
@Data
@Builder
public class PassengerResponse {
    private Long passengerId;
    private String firstName;
    private String lastName;
    private Integer age;
    private String seatNumber;
    private String cabinClass;
    private Boolean checkedIn;
}
