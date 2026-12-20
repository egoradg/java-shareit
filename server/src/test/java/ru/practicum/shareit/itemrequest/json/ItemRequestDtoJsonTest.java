package ru.practicum.shareit.itemrequest.json;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.itemrequest.dto.RequestAnswer;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemRequestDtoJsonTest {

    @Autowired
    private JacksonTester<ItemRequestDto> json;

    @Test
    void testToJson() throws Exception {
        User user = new User();
        user.setId(3L);
        user.setName("Иван Иванов");
        user.setEmail("ivan@example.com");

        RequestAnswer answer1 = new RequestAnswer();
        answer1.setId(1L);
        answer1.setName("Дрель");
        answer1.setOwnerId(3L);

        RequestAnswer answer2 = new RequestAnswer();
        answer2.setId(2L);
        answer2.setName("Молоток");
        answer2.setOwnerId(3L);

        ItemRequestDto dto = new ItemRequestDto(
                1L,
                "Нужна дрель для ремонта",
                user,
                LocalDateTime.of(2026, 12, 21, 10, 0, 0),
                List.of(answer1, answer2));

        JsonContent<ItemRequestDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.description")
                .isEqualTo("Нужна дрель для ремонта");
        assertThat(result).extractingJsonPathNumberValue("$.requestor.id").isEqualTo(3);
        assertThat(result).extractingJsonPathStringValue("$.requestor.email")
                .isEqualTo("ivan@example.com");
        assertThat(result).extractingJsonPathStringValue("$.created")
                .isEqualTo("2026-12-21T10:00:00");
        assertThat(result).extractingJsonPathArrayValue("$.items").hasSize(2);
        assertThat(result).extractingJsonPathNumberValue("$.items[0].id").isEqualTo(1);
        assertThat(result).extractingJsonPathStringValue("$.items[0].name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathNumberValue("$.items[1].id").isEqualTo(2);
        assertThat(result).extractingJsonPathStringValue("$.items[1].name").isEqualTo("Молоток");
    }

    @Test
    void testFromJson() throws Exception {
        String content = """
                {
                  "description": "Нужна дрель для ремонта"
                }
                """;

        ItemRequestDto dto = json.parseObject(content);

        assertThat(dto.getDescription()).isEqualTo("Нужна дрель для ремонта");
    }
}