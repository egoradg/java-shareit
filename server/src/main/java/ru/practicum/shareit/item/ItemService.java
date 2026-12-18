package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;

import java.util.List;

public interface ItemService {
    ItemDto getItemById(Long id, Long userId);

    List<ItemDto> getItemsByUserId(Long userId);

    ItemDto addItem(RequestItemDto item, Long userId);

    ItemDto updateItem(RequestItemDto newItem, Long itemId, Long userId);

    List<ItemDto> getItemsByText(String text);

    void deleteItem(Long id);

    CommentDto addNewComment( Long userId, Long itemId, CommentDto comment);

    List<Item> findAllByRequestIdInAndAvailableOrderByCreatedDesc(List<Long> requestsIds, boolean b);

    List<Item> findByRequestIdAndAvailableOrderByCreatedDesc(long requestId, boolean b);
}
