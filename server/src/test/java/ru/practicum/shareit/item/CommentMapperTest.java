package ru.practicum.shareit.item;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

public class CommentMapperTest {
    private Comment comment;
    private CommentDto dto;
    private Item item;
    private User user;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(2L);

        user = new User();
        user.setId(3L);
        user.setName("Author");

        comment = new Comment();
        comment.setId(1L);
        comment.setText("some text");
        comment.setItem(item);
        comment.setAuthor(user);
        comment.setCreated(LocalDateTime.now());

        dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setItem(comment.getItem());
        dto.setAuthorName(user.getName());
        dto.setCreated(comment.getCreated());
    }

    @Test
    void toCommentDtoTest() {
        CommentDto newDto = CommentMapper.toCommentDto(comment);

        Assertions.assertEquals(dto.getId(), newDto.getId());
        Assertions.assertEquals(dto.getText(), newDto.getText());
        Assertions.assertEquals(dto.getItem(), newDto.getItem());
        Assertions.assertEquals(dto.getAuthorName(), newDto.getAuthorName());
        Assertions.assertEquals(dto.getCreated(), newDto.getCreated());
    }

    @Test
    void toCommentTest() {
        Comment newComment = CommentMapper.toComment(dto, item, user);

        Assertions.assertEquals(comment.getId(), newComment.getId());
        Assertions.assertEquals(comment.getText(), newComment.getText());
        Assertions.assertEquals(comment.getItem(), newComment.getItem());
        Assertions.assertEquals(comment.getAuthor(), newComment.getAuthor());
        Assertions.assertEquals(comment.getCreated(), newComment.getCreated());
    }
}