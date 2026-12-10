package ru.practicum.shareit.item.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import ru.practicum.shareit.item.Item;

import java.time.LocalDateTime;

@Getter @Setter @ToString
public class CommentDto {

    private Long id;

    @NotNull
    private String text;

    @NotNull
    private Item item;

    @NotNull
    private String authorName;

    private LocalDateTime created;
}
