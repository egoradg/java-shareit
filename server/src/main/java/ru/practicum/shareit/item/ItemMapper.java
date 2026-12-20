package ru.practicum.shareit.item;

import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingMapper;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.itemrequest.ItemRequest;
import ru.practicum.shareit.itemrequest.ItemRequestMapper;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserMapper;

import java.time.LocalDateTime;
import java.util.List;

public class ItemMapper {
    public static Item toItem(ItemDto itemDto) {
        ItemRequestDto request = itemDto.getRequest();
        Item item = new Item();
        item.setId(itemDto.getId());
        item.setName(itemDto.getName());
        item.setDescription(itemDto.getDescription());
        item.setAvailable(itemDto.getAvailable());
        item.setOwner(UserMapper.toUser(itemDto.getOwner()));
        if (request != null)
            item.setRequest(ItemRequestMapper.toItemRequest(request));
        return item;
    }

    public static ItemDto toItemDto(Item item, List<Booking> bookings, List<CommentDto> comments) {
        ItemRequest request = item.getRequest();
        ItemDto itemWithDates = new ItemDto(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getAvailable(),
                UserMapper.toUserDto(item.getOwner()),
                request != null ? ItemRequestMapper.toItemRequestDto(request, null) : null,
                comments
        );
        if (bookings == null || bookings.isEmpty())
            return itemWithDates;

        Booking current = bookings.getFirst() != null ? bookings.getFirst() : null;
        if (bookings.size() == 1) {
            if (current.getStart().isBefore(LocalDateTime.now())) {
                itemWithDates.setLastBooking(BookingMapper.toBookingDto(current));
            } else {
                itemWithDates.setNextBooking(BookingMapper.toBookingDto(current));
            }
            return itemWithDates;
        }

        Booking next = bookings.get(1);

        itemWithDates.setLastBooking(BookingMapper.toBookingDto(current));
        itemWithDates.setNextBooking(BookingMapper.toBookingDto(next));

        return itemWithDates;
    }

    public static Item toItemFromRequest(RequestItemDto itemDto) {
        Item item = new Item();
        item.setName(itemDto.getName());
        item.setDescription(itemDto.getDescription());
        item.setAvailable(itemDto.getAvailable());
        //item.setOwner(UserMapper.toUser(itemDto.getOwner()));
        //item.setRequest(ItemRequestMapper.toItemRequest(itemDto.getRequest()));
        return item;
    }
}
