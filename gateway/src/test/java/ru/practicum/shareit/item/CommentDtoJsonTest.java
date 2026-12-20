package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.item.dto.CommentDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class CommentDtoJsonTest {

    @Autowired
    private JacksonTester<CommentDto> json;

    @Test
    void testToJson() throws Exception {
        CommentDto dto = new CommentDto();
        dto.setText("Отличная вещь, всем рекомендую");

        JsonContent<CommentDto> result = json.write(dto);

        assertThat(result).extractingJsonPathStringValue("$.text")
                .isEqualTo("Отличная вещь, всем рекомендую");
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