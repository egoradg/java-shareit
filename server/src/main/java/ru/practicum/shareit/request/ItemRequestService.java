package ru.practicum.shareit.request;

import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

public interface ItemRequestService {

    ItemRequestDto getRequestById(long requestId);

    List<ItemRequestDto> getAllRequests();

    List<ItemRequestDto> getUserRequests(Long UserId);

    ItemRequestDto create(Long userId, ItemRequestDto itemRequestDto);

    ItemRequestDto updateRequest(Long requestId, ItemRequestDto newRequest);

    void delete(Long requestId);
}