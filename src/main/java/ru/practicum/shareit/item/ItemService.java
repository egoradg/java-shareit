package ru.practicum.shareit.item;

import jakarta.validation.constraints.Positive;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemWithBookingDates;
import ru.practicum.shareit.item.dto.RequestItemDto;

import java.util.List;

public interface ItemService {
    ItemDto getItemById(Long id, Long userId);

    List<ItemDto> getItemsByUserId(Long userId);

    ItemDto addItem(RequestItemDto item, Long userId);

    ItemDto updateItem(RequestItemDto newItem, Long itemId, Long userId);

    List<ItemDto> getItemsByText(String text);

    void deleteItem(Long id);

    CommentDto addNewComment(@Positive Long userId, Long itemId, Comment comment);
}
