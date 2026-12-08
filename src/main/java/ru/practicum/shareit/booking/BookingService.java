package ru.practicum.shareit.booking;

import jakarta.validation.constraints.Positive;

import java.util.List;

public interface BookingService {

    BookingDto findById(Long bookingId);

    BookingDto create(BookingCreateRequest newBooking, Long userId);

    BookingDto update(Long bookingId, Long userId, BookingDto newBooking);

    BookingDto confirmStatus(Long bookingId, Long userId, Boolean approve/*, String review*/);

    void delete(Long bookingId);

    List<BookingDto> findAllByUser(String state, Long userId);

    List<BookingDto> getAllUserBookings(String state, Long userId);
}
