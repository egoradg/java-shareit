package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.ValidationGroups;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.User;

/**
 * TODO Sprint add-controllers.
 */
@Data
@AllArgsConstructor
public class ItemDto {
    @Null(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private Long id;

    @NotBlank(groups = ValidationGroups.CreateGroup.class)
    private String name;

    @NotBlank(groups = ValidationGroups.CreateGroup.class)
    private String description;

    @NotNull(groups = ValidationGroups.CreateGroup.class)
    private Boolean available;

    @Null(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private User owner;

    private ItemRequest request;
}
