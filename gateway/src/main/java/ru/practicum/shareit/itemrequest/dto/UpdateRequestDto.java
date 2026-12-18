package ru.practicum.shareit.itemrequest.dto;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class UpdateRequestDto {

    @Positive
    private long id;

    private String description;
}
