package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.ValidationGroups;

@Data
@AllArgsConstructor
public class UserDto {
    @Positive(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private Long id;

    @NotBlank(groups = ValidationGroups.CreateGroup.class)
    private String name;

    @Email(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    @NotNull(groups = ValidationGroups.CreateGroup.class)
    private String email;
}
