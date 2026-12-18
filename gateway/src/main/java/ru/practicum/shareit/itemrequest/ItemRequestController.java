package ru.practicum.shareit.itemrequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.itemrequest.dto.CreateRequestDto;
import ru.practicum.shareit.itemrequest.dto.UpdateRequestDto;

@RestController
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ItemRequestController {
    private final ItemRequestClient client;

    @GetMapping("/all")
    public ResponseEntity<Object> getAllRequests(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        log.info("Get all requests, userId={}", userId);
        return client.getAllRequests(userId);
    }

    @GetMapping
    public ResponseEntity<Object> getUserRequests(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        log.info("Get all requests, userId={}", userId);
        return client.getUserRequests(userId);
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<Object> getRequestById(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId,
            @PathVariable @Positive Long requestId) {
        log.info("Get request {}, userId={}", requestId, userId);
        return client.getRequestById(userId, requestId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Object> createRequest(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId,
            @RequestBody @Valid CreateRequestDto dto) {
        log.info("Create request {}, userId={}", dto, userId);
        return client.createRequest(userId, dto);
    }

    @PatchMapping("/{requestId}")
    public ResponseEntity<Object> updateRequest(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId,
            @PathVariable @Positive Long requestId,
            @RequestBody @Valid UpdateRequestDto dto) {
        log.info("Update request {}, userId={}", requestId, userId);
        return client.updateRequest(userId, requestId, dto);
    }

    @DeleteMapping("/{requestId}")
    public ResponseEntity<Object> deleteRequest(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId,
            @PathVariable @Positive Long requestId) {
        log.info("Delete request {}, userId={}", requestId, userId);
        return client.deleteRequest(userId, requestId);
    }
}