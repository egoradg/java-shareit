package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemWithBookingDates;

import java.util.List;

public interface ItemService {
    ItemDto getItemById(Long id);

    List<ItemWithBookingDates> getItemsByUserId(Long userId);

    ItemDto addItem(ItemDto item, Long userId);

    ItemDto updateItem(ItemDto newItem, Long itemId, Long userId);

    List<ItemDto> getItemsByText(String text);

    void deleteItem(Long id);

}
