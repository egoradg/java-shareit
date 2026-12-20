package ru.practicum.shareit.itemrequest.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TODO Sprint add-item-requests.
 */
@Data
@AllArgsConstructor
public class ItemRequestDto {
    private long id;

    private String description;

    private User requestor;

    private LocalDateTime created;

    private List<RequestAnswer> items;
}
