package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestDto;

public class ItemRequestMapper {
    public static ItemRequestDto toItemRequestDto(ItemRequest itemRequest) {
        return new ItemRequestDto(
                itemRequest.getId(),
                itemRequest.getDescription(),
                itemRequest.getRequestor(),
                itemRequest.getCreated()
        );
    }

    public static ItemRequest toItemRequest(ItemRequestDto dto) {
        ItemRequest request = new ItemRequest();
                request.setId(dto.getId());
                request.setDescription(dto.getDescription());
                request.setRequestor(dto.getRequestor());
                request.setCreated(dto.getCreated());
        return request;
    }
}