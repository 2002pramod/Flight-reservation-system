package Airline.FlightReservation.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BookingRequestDTO {
    private Long flightId;
    private Long userId;
    private LocalDateTime bookingDate;
    private int seatNumber;
}
