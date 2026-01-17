package Airline.FlightReservation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BookingResponseDTO {

    private Long id;
    private Long flightId;
    private Long userId;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime bookingDate;
    private String status;
    private int seatNumber;
}

