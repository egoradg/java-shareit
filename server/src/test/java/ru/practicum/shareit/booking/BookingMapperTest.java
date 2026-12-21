package ru.practicum.shareit.booking;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

public class BookingMapperTest {
    private Booking booking;
    private BookingDto dto;

    @BeforeEach
    void setUp() {
        Item item = new Item();
        item.setId(2L);

        User user = new User();
        user.setId(3L);

        booking = new Booking();
        booking.setId(1L);
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStart(LocalDateTime.now());
        booking.setEnd(LocalDateTime.now().plusDays(1));
        booking.setStatus(BookingStatus.APPROVED);

        dto = new BookingDto(
                booking.getId(),
                booking.getStart(),
                booking.getEnd(),
                booking.getItem(),
                booking.getBooker(),
                booking.getStatus()
        );
    }


    @Test
    void toDtoTest() {
        BookingDto newDto = BookingMapper.toBookingDto(booking);

        Assertions.assertEquals(dto, newDto);
    }

    @Test
    void toBookingTest() {
        Booking newBooking = BookingMapper.toBooking(dto);

        Assertions.assertEquals(booking.getId(), newBooking.getId());
        Assertions.assertEquals(booking.getStart(), newBooking.getStart());
        Assertions.assertEquals(booking.getEnd(), newBooking.getEnd());
        Assertions.assertEquals(booking.getStatus(), newBooking.getStatus());
    }

    @Test
    void fromRequestToBookingTest() {
        BookingCreateRequest request = new BookingCreateRequest(
                booking.getStart(),
                booking.getEnd(),
                booking.getItem().getId());

        Booking newBooking = BookingMapper.createRequestToBooking(request);

        Assertions.assertEquals(booking.getStart(), newBooking.getStart());
        Assertions.assertEquals(booking.getEnd(), newBooking.getEnd());
    }
}
