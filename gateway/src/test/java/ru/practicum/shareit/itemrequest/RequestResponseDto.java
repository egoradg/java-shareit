package ru.practicum.shareit.itemrequest;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.Id;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class RequestResponseDto {
    private long id;

    private String description;

    private Id requestor;

    private LocalDateTime created;

    private List<Id> items;
}
