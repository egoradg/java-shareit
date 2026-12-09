package ru.practicum.shareit.item;

import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemWithBookingDates;

import java.time.LocalDateTime;
import java.util.List;

public class ItemMapper {
    public static ItemDto toItemDto(Item item) {
        return new ItemDto(
                item.getId(),
                item.getName(),
                item.getDescription(),
                item.getAvailable(),
                item.getOwner(),
                item.getRequest()
        );
    }

    public static Item toItem(ItemDto itemDto) {
        Item item = new Item();
        item.setId(itemDto.getId());
        item.setName(itemDto.getName());
        item.setDescription(itemDto.getDescription());
        item.setAvailable(itemDto.getAvailable());
        item.setOwner(itemDto.getOwner());
        item.setRequest(itemDto.getRequest());
        return item;
    }

    public static ItemWithBookingDates toItemWithDates(Item item, List<Booking> bookings) {
        ItemWithBookingDates itemWithDates = new ItemWithBookingDates(item.getId(),
                item.getName(),
                item.getDescription(),
                item.getAvailable(),
                item.getOwner(),
                item.getRequest()
        );
        if (bookings == null || bookings.isEmpty())
            return itemWithDates;

        Booking current = bookings.getFirst() != null ? bookings.getFirst() : null;
        if (bookings.size() == 1) {
            if (current.getStart().isBefore(LocalDateTime.now())) {
                itemWithDates.setCurrentBookingStart(current.getStart());
                itemWithDates.setCurrentBookingEnd(current.getEnd());
            } else {
                itemWithDates.setFutureBookingStart(current.getStart());
                itemWithDates.setFutureBookingEnd(current.getEnd());
            }
            return itemWithDates;
        }

        Booking next = bookings.get(1);

        itemWithDates.setCurrentBookingStart(current.getStart());
        itemWithDates.setCurrentBookingEnd(current.getEnd());
        itemWithDates.setFutureBookingStart(next.getStart());
        itemWithDates.setFutureBookingEnd(next.getEnd());

        return itemWithDates;
    }
}
