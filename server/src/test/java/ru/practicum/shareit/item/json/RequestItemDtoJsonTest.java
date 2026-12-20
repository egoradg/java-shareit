package ru.practicum.shareit.item.json;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.item.dto.RequestItemDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RequestItemDtoJsonTest {

    @Autowired
    private JacksonTester<RequestItemDto> json;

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