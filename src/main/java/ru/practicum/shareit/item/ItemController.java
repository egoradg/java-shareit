package ru.practicum.shareit.item;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.ValidationGroups;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;

import java.util.ArrayList;
import java.util.List;

/**
 * TODO Sprint add-controllers.
 */
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService service;

    @GetMapping
    public List<ItemDto> getUsersItems(@RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return service.getItemsByUserId(userId);
    }

    @GetMapping("/{itemId}")
    public ItemDto getItemById(@PathVariable Long itemId, @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        System.out.println("-".repeat(30));
        System.out.println(itemId);
        System.out.println(userId);
        System.out.println("-".repeat(30));
        return service.getItemById(itemId, userId);
    }

    @GetMapping("/search")
    public List<ItemDto> getItemByText(@RequestParam String text) {
        if (text.isBlank()) return new ArrayList<>();
        return service.getItemsByText(text);
    }

    @PostMapping
    public ItemDto addItem(
            @RequestBody @Validated(ValidationGroups.CreateGroup.class) RequestItemDto item,
            @RequestHeader("X-Sharer-User-Id") Long userId) {
        return service.addItem(item, userId);
    }

    @PatchMapping("/{itemId}")
    public ItemDto updateItem(
            @RequestBody @Validated(ValidationGroups.UpdateGroup.class) RequestItemDto item,
            @PathVariable Long itemId, @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return service.updateItem(item, itemId, userId);
    }

    @DeleteMapping("/{itemId}")
    public void deleteItem(@PathVariable Long itemId) {
        service.deleteItem(itemId);
    }

    @PostMapping("/{itemId}/comment")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto addNewComment(@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
                                    @PathVariable Long itemId,
                                    @RequestBody Comment comment) {
        return service.addNewComment(userId, itemId, comment);
    }
}
