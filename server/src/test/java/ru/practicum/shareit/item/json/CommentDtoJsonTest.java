package ru.practicum.shareit.item.json;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.dto.CommentDto;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class CommentDtoJsonTest {

    @Autowired
    private JacksonTester<CommentDto> json;

    @Test
    void testToJson() throws Exception {
        Item item = new Item();
        item.setId(2L);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная дрель");
        item.setAvailable(true);

        CommentDto dto = new CommentDto();
        dto.setId(1L);
        dto.setText("Отличная вещь, всем рекомендую");
        dto.setItem(item);
        dto.setAuthorName("Иван Иванов");
        dto.setCreated(LocalDateTime.of(2024, 1, 15, 14, 30, 0));

        JsonContent<CommentDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.text")
                .isEqualTo("Отличная вещь, всем рекомендую");
        assertThat(result).extractingJsonPathNumberValue("$.item.id").isEqualTo(2);
        assertThat(result).extractingJsonPathStringValue("$.item.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.authorName")
                .isEqualTo("Иван Иванов");
        assertThat(result).extractingJsonPathStringValue("$.created")
                .isEqualTo("2024-01-15T14:30:00");
    }

    @Test
    void testFromJson() throws Exception {
        String content = """
                {
                  "text": "Отличная вещь, всем рекомендую"
                }
                """;

        CommentDto dto = json.parseObject(content);

        assertThat(dto.getText()).isEqualTo("Отличная вещь, всем рекомендую");
    }
}