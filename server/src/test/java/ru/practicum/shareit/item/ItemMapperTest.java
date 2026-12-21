package ru.practicum.shareit.item;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.itemrequest.ItemRequest;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserMapper;

import java.time.LocalDateTime;
import java.util.List;

public class ItemMapperTest {
    private Item item;
    private ItemDto itemDto;
    private User user;
    private ItemRequest request;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Глеб");
        user.setEmail("user@example.com");

        request = new ItemRequest();
        request.setId(5L);

        item = new Item();
        item.setId(2L);
        item.setName("Молоток");
        item.setDescription("Крепкий молоток");
        item.setAvailable(true);
        item.setOwner(user);
        item.setRequest(request);

        itemDto = new ItemDto(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getAvailable(),
                UserMapper.toUserDto(user),
                null,
                null
        );
    }

    @Test
    void toItemTest() {
        Item newItem = ItemMapper.toItem(itemDto);

        Assertions.assertEquals(item.getId(), newItem.getId());
        Assertions.assertEquals(item.getName(), newItem.getName());
        Assertions.assertEquals(item.getDescription(), newItem.getDescription());
        Assertions.assertEquals(item.getAvailable(), newItem.getAvailable());
        Assertions.assertEquals(user.getId(), newItem.getOwner().getId());
    }

    @Test
    void toItemDtoWithPastBookingTest() {
        Booking pastBooking = new Booking();
        pastBooking.setId(10L);
        pastBooking.setItem(item);
        pastBooking.setBooker(user);
        pastBooking.setStart(LocalDateTime.now().minusDays(2));
        pastBooking.setEnd(LocalDateTime.now().minusDays(1));
        pastBooking.setStatus(BookingStatus.APPROVED);

        List<Booking> bookings = List.of(pastBooking);

        ItemDto newDto = ItemMapper.toItemDto(item, bookings, null);

        Assertions.assertNotNull(newDto.getLastBooking());
        Assertions.assertEquals(pastBooking.getId(), newDto.getLastBooking().getId());
        Assertions.assertNull(newDto.getNextBooking());
    }

    @Test
    void toItemDtoWithFutureBookingTest() {
        Booking futureBooking = new Booking();
        futureBooking.setId(11L);
        futureBooking.setItem(item);
        futureBooking.setBooker(user);
        futureBooking.setStart(LocalDateTime.now().plusDays(1));
        futureBooking.setEnd(LocalDateTime.now().plusDays(2));
        futureBooking.setStatus(BookingStatus.APPROVED);

        List<Booking> bookings = List.of(futureBooking);

        ItemDto newDto = ItemMapper.toItemDto(item, bookings, null);

        Assertions.assertNotNull(newDto.getNextBooking());
        Assertions.assertEquals(futureBooking.getId(), newDto.getNextBooking().getId());
        Assertions.assertNull(newDto.getLastBooking());
    }

    @Test
    void toItemDtoWithBookingsTest() {
        Booking lastBooking = new Booking();
        lastBooking.setId(10L);
        lastBooking.setItem(item);
        lastBooking.setBooker(user);
        lastBooking.setStart(LocalDateTime.now().minusDays(2));
        lastBooking.setEnd(LocalDateTime.now().minusDays(1));
        lastBooking.setStatus(BookingStatus.APPROVED);

        Booking nextBooking = new Booking();
        nextBooking.setId(11L);
        nextBooking.setItem(item);
        nextBooking.setBooker(user);
        nextBooking.setStart(LocalDateTime.now().plusDays(1));
        nextBooking.setEnd(LocalDateTime.now().plusDays(2));
        nextBooking.setStatus(BookingStatus.APPROVED);

        List<Booking> bookings = List.of(lastBooking, nextBooking);

        ItemDto newDto = ItemMapper.toItemDto(item, bookings, null);

        Assertions.assertNotNull(newDto.getLastBooking());
        Assertions.assertNotNull(newDto.getNextBooking());
        Assertions.assertEquals(lastBooking.getId(), newDto.getLastBooking().getId());
        Assertions.assertEquals(nextBooking.getId(), newDto.getNextBooking().getId());
    }

    @Test
    void toItemDtoWithCommentsTest() {
        CommentDto comment = new CommentDto();
        comment.setId(100L);
        comment.setText("хорошая дрель!");
        comment.setAuthorName("Иван");
        comment.setCreated(LocalDateTime.now());

        List<CommentDto> comments = List.of(comment);

        ItemDto newDto = ItemMapper.toItemDto(item, null, comments);

        Assertions.assertEquals(1, newDto.getComments().size());
        Assertions.assertEquals("хорошая дрель!", newDto.getComments().getFirst().getText());
    }

    @Test
    void toItemFromRequestTest() {
        RequestItemDto requestDto = new RequestItemDto();
        requestDto.setName("Дрель");
        requestDto.setDescription("Аккумуляторная дрель");
        requestDto.setAvailable(false);

        Item newItem = ItemMapper.toItemFromRequest(requestDto);

        Assertions.assertEquals(requestDto.getName(), newItem.getName());
        Assertions.assertEquals(requestDto.getDescription(), newItem.getDescription());
        Assertions.assertEquals(requestDto.getAvailable(), newItem.getAvailable());
        Assertions.assertNull(newItem.getOwner());
        Assertions.assertNull(newItem.getRequest());
    }
}