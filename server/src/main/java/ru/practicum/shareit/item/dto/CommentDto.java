package ru.practicum.shareit.item.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.practicum.shareit.item.Item;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class CommentDto {

    private Long id;

    private String text;

    private Item item;

    private String authorName;

    private LocalDateTime created;
}
