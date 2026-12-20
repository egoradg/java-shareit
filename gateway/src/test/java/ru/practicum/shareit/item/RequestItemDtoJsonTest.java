package ru.practicum.shareit.item;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.item.dto.RequestItemDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RequestItemDtoJsonTest {

    @Autowired
    private JacksonTester<RequestItemDto> json;

    @Test
    void testToJson() throws Exception {
        RequestItemDto dto = new RequestItemDto();
        dto.setName("Дрель");
        dto.setDescription("Аккумуляторная дрель");
        dto.setAvailable(true);
        dto.setRequestId(5L);

        JsonContent<RequestItemDto> result = json.write(dto);

        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.description")
                .isEqualTo("Аккумуляторная дрель");
        assertThat(result).extractingJsonPathBooleanValue("$.available").isTrue();
        assertThat(result).extractingJsonPathNumberValue("$.requestId").isEqualTo(5);
    }

    @Test
    void testFromJson() throws Exception {
        String content = """
                 {
                  "name": "Дрель",
                  "description": "Аккумуляторная дрель",
                  "available": true,
                  "requestId": 5
                 }
                """;

        RequestItemDto dto = json.parseObject(content);

        assertThat(dto.getName()).isEqualTo("Дрель");
        assertThat(dto.getDescription()).isEqualTo("Аккумуляторная дрель");
        assertThat(dto.getAvailable()).isTrue();
        assertThat(dto.getRequestId()).isEqualTo(5L);
    }
}