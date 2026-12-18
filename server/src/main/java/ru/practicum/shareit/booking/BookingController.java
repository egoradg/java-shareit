package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;

import java.util.List;

/**
 * TODO Sprint add-bookings.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/bookings")
public class BookingController {
    private final BookingService service;

    @GetMapping
    public List<BookingDto> getAllBookings(@RequestParam(required = false) String state, @RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.findAllByUser(state, userId);
    }

    @GetMapping("/owner")
    public List<BookingDto> getAllUserBookings(@RequestParam(required = false) String state, @RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.getAllUserBookings(state, userId);
    }

    @GetMapping("/{bookingId}")
    public BookingDto getBookingById(@PathVariable Long bookingId, @RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.findById(bookingId, userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDto addNewBooking(
            @RequestHeader("X-Sharer-User-Id") Long userId,
            @RequestBody BookingCreateRequest newBooking) {
        return service.create(newBooking, userId);
    }

    @PatchMapping("/{bookingId}")
    public BookingDto updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestHeader("X-Sharer-User-Id") Long userId,
            @RequestParam Boolean approved) {
        return service.confirmStatus(bookingId, userId, approved);
    }

    @DeleteMapping("/{bookingId}")
    public void deleteBooking(@PathVariable Long bookingId) {
        service.delete(bookingId);
    }
}
