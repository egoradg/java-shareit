package ru.practicum.shareit.itemrequest;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.itemrequest.dto.RequestAnswer;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;
import java.util.List;

public class ItemRequestMapperTest {
    private ItemRequest itemRequest;
    private ItemRequestDto dto;
    private List<RequestAnswer> answers;

    @BeforeEach
    void setUp() {
        User requestor = new User();
        requestor.setId(1L);
        requestor.setName("Иван");
        requestor.setEmail("user@example.com");

        itemRequest = new ItemRequest();
        itemRequest.setId(2L);
        itemRequest.setDescription("Нужна дрель");
        itemRequest.setRequestor(requestor);
        itemRequest.setCreated(LocalDateTime.now());

        RequestAnswer answer = new RequestAnswer();
        answer.setId(10L);
        answer.setName("Дрель");
        answer.setOwnerId(3L);

        answers = List.of(answer);

        dto = new ItemRequestDto(
                itemRequest.getId(),
                itemRequest.getDescription(),
                itemRequest.getRequestor(),
                itemRequest.getCreated(),
                answers
        );
    }

    @Test
    void toItemRequestDtoTest() {
        ItemRequestDto newDto = ItemRequestMapper.toItemRequestDto(itemRequest, answers);

        Assertions.assertEquals(dto, newDto);
    }

    @Test
    void toItemRequestDtoWithNullAnswersTest() {
        ItemRequestDto newDto = ItemRequestMapper.toItemRequestDto(itemRequest, null);

        Assertions.assertEquals(itemRequest.getId(), newDto.getId());
        Assertions.assertEquals(itemRequest.getDescription(), newDto.getDescription());
        Assertions.assertEquals(itemRequest.getRequestor(), newDto.getRequestor());
        Assertions.assertEquals(itemRequest.getCreated(), newDto.getCreated());
        Assertions.assertNull(newDto.getItems());
    }

    @Test
    void toItemRequestTest() {
        ItemRequest newRequest = ItemRequestMapper.toItemRequest(dto);

        Assertions.assertEquals(itemRequest.getId(), newRequest.getId());
        Assertions.assertEquals(itemRequest.getDescription(), newRequest.getDescription());
        Assertions.assertEquals(itemRequest.getRequestor(), newRequest.getRequestor());
        Assertions.assertEquals(itemRequest.getCreated(), newRequest.getCreated());
    }
}