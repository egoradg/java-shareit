package ru.practicum.shareit.itemrequest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemRequestDtoJsonTest {

    @Autowired
    private JacksonTester<ItemRequestDto> json;

    @Test
    void testToJson() throws Exception {
        ItemRequestDto dto = new ItemRequestDto("Нужна дрель для ремонта");

        JsonContent<ItemRequestDto> result = json.write(dto);

        assertThat(result).extractingJsonPathStringValue("$.description")
                .isEqualTo("Нужна дрель для ремонта");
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