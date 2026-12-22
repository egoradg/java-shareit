package ru.practicum.shareit.booking;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.Id;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BookingResponseDto {
    private long id;

    private LocalDateTime start;

    private LocalDateTime end;

    private Id item;

    private Id booker;

    private String status;
}