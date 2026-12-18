package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

public interface BookingService {

    BookingDto findById(Long bookingId, Long userId);

    BookingDto create(BookingCreateRequest newBooking, Long userId);

    BookingDto confirmStatus(Long bookingId, Long userId, Boolean approve/*, String review*/);

    void delete(Long bookingId);

    List<BookingDto> findAllByUser(String state, Long userId);

    List<BookingDto> getAllUserBookings(String state, Long userId);
}
