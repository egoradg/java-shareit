package ru.practicum.shareit.booking.json;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingCreateRequestJsonTest {

    @Autowired
    private JacksonTester<BookingCreateRequest> json;

    @Test
    void testFromJson() throws Exception {
        String content = """
                {
                  "start": "2024-01-10T10:00:00",
                  "end": "2024-01-20T12:00:00",
                  "itemId": 1
                }
                """;

        BookingCreateRequest dto = json.parseObject(content);

        assertThat(dto.getStart()).isEqualTo(LocalDateTime.of(2024, 1, 10, 10, 0, 0));
        assertThat(dto.getEnd()).isEqualTo(LocalDateTime.of(2024, 1, 20, 12, 0, 0));
        assertThat(dto.getItemId()).isEqualTo(1L);
    }
}