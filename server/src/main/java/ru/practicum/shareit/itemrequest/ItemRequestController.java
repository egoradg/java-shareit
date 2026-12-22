package ru.practicum.shareit.itemrequest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;

import java.util.List;

/**
 * TODO Sprint add-item-requests.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/requests")
public class ItemRequestController {

    private final ItemRequestService service;

    @GetMapping("/all")
    public List<ItemRequestDto> getAllRequests(@RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.getAllRequests(userId);
    }

    @GetMapping
    public List<ItemRequestDto> getUserRequests(@RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.getUserRequests(userId);
    }

    @GetMapping("/{requestId}")
    public ItemRequestDto getRequestById(@PathVariable Long requestId) {
        return service.getRequestById(requestId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemRequestDto createRequest(
            @RequestHeader("X-Sharer-User-Id") Long userId,
            @RequestBody ItemRequestDto newRequest) {
        return service.create(userId, newRequest);
    }

    @PatchMapping("/{requestId}")
    public ItemRequestDto updateRequest(
            @RequestHeader("X-Sharer-User-Id") Long userId,
            @PathVariable Long requestId,
            @RequestBody ItemRequestDto newRequest) {
        return service.updateRequest(requestId, newRequest);
    }

    @DeleteMapping("/{requestId}")
    public void deleteRequest(@RequestHeader("X-Sharer-User-Id") Long userId,
                              @PathVariable Long requestId) {
        service.delete(requestId);
    }
}
