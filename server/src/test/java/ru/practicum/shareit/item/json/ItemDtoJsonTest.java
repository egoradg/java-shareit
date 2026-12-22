package ru.practicum.shareit.item.json;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class ItemDtoJsonTest {

    @Autowired
    private JacksonTester<ItemDto> json;

    @Test
    void testToJson() throws Exception {
        UserDto owner = new UserDto(3L, "Иван Иванов", "ivan@example.com");
        ItemRequestDto request = new ItemRequestDto();
        request.setDescription("Нужна дрель для ремонта");

        Item item = new Item();
        item.setId(2L);
        item.setName("Дрель");
        item.setDescription("Аккумуляторная дрель");
        item.setAvailable(true);

        User user = new User();
        user.setId(3L);
        user.setName("Иван Иванов");
        user.setEmail("ivan@example.com");

        BookingDto lastBooking = new BookingDto(
                10L,
                LocalDateTime.of(2024, 1, 1, 10, 0, 0),
                LocalDateTime.of(2024, 1, 5, 12, 0, 0),
                item,
                user,
                BookingStatus.APPROVED);

        BookingDto nextBooking = new BookingDto(
                11L,
                LocalDateTime.of(2024, 2, 1, 10, 0, 0),
                LocalDateTime.of(2024, 2, 5, 12, 0, 0),
                item,
                user,
                BookingStatus.WAITING);

        CommentDto comment = new CommentDto();
        comment.setId(20L);
        comment.setText("Отличная вещь");
        comment.setAuthorName("Пётр Петров");
        comment.setCreated(LocalDateTime.of(2024, 1, 6, 9, 0, 0));

        ItemDto dto = new ItemDto(
                2L,
                "Дрель",
                "Аккумуляторная дрель",
                true,
                owner,
                request,
                lastBooking,
                nextBooking,
                List.of(comment));

        JsonContent<ItemDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.id").isEqualTo(2);
        assertThat(result).extractingJsonPathStringValue("$.name").isEqualTo("Дрель");
        assertThat(result).extractingJsonPathStringValue("$.description")
                .isEqualTo("Аккумуляторная дрель");
        assertThat(result).extractingJsonPathBooleanValue("$.available").isTrue();
        assertThat(result).extractingJsonPathNumberValue("$.owner.id").isEqualTo(3);
        assertThat(result).extractingJsonPathStringValue("$.owner.email")
                .isEqualTo("ivan@example.com");
        assertThat(result).extractingJsonPathStringValue("$.request.description")
                .isEqualTo("Нужна дрель для ремонта");
        assertThat(result).extractingJsonPathNumberValue("$.lastBooking.id").isEqualTo(10);
        assertThat(result).extractingJsonPathStringValue("$.lastBooking.status")
                .isEqualTo("APPROVED");
        assertThat(result).extractingJsonPathNumberValue("$.nextBooking.id").isEqualTo(11);
        assertThat(result).extractingJsonPathStringValue("$.nextBooking.status")
                .isEqualTo("WAITING");
        assertThat(result).extractingJsonPathArrayValue("$.comments").hasSize(1);
        assertThat(result).extractingJsonPathStringValue("$.comments[0].text")
                .isEqualTo("Отличная вещь");
    }
}