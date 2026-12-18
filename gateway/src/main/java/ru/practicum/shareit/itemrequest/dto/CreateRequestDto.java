package ru.practicum.shareit.itemrequest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateRequestDto {
    @Null
    @Positive
    private long id;

    @NotBlank
    private String description;
}