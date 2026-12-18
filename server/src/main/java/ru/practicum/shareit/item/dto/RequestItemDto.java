package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.practicum.shareit.ValidationGroups;

@Data
public class RequestItemDto {
    @NotBlank(groups = ValidationGroups.CreateGroup.class)
    private String name;

    @NotBlank(groups = ValidationGroups.CreateGroup.class)
    private String description;

    @NotNull(groups = ValidationGroups.CreateGroup.class)
    private Boolean available;

    private Long requestId;
}
