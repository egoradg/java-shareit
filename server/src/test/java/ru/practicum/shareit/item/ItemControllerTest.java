package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserDto;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ItemControllerTest {
    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemController controller;

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private MockMvc mvc;

    private final long userId = 1L;
    private final long itemId = 10L;
    private final long requestId = 100L;
    private final long ownerId = 2L;

    private final UserDto user = new UserDto();
    private final ItemRequestDto request = new ItemRequestDto();
    private final BookingDto booking1 = new BookingDto();
    private final BookingDto booking2 = new BookingDto();

    private RequestItemDto requestItemDto;
    private ItemDto itemResponseDto;
    private CommentDto commentDto;

    @BeforeEach
    void setUp() {
        user.setId(ownerId);
        request.setId(requestId);
        booking1.setId(20L);
        booking2.setId(30L);

        mvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();

        requestItemDto = new RequestItemDto();
        requestItemDto.setName("Дрель");
        requestItemDto.setDescription("Аккумуляторная дрель");
        requestItemDto.setAvailable(true);
        requestItemDto.setRequestId(requestId);

        itemResponseDto = new ItemDto(
                itemId,
                "Дрель",
                "Аккумуляторная дрель",
                true,
                user,
                request,
                List.of(new CommentDto()));
        itemResponseDto.setLastBooking(booking1);
        itemResponseDto.setNextBooking(booking2);

        commentDto = new CommentDto();
        commentDto.setText("Мощная дрель!");
    }

    @Test
    void getUsersItems() throws Exception {
        when(itemService.getItemsByUserId(userId))
                .thenReturn(List.of(itemResponseDto));

        mvc.perform(get("/items")
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(itemResponseDto.getId()), Long.class))
                .andExpect(jsonPath("$[0].name", is(itemResponseDto.getName())))
                .andExpect(jsonPath("$[0].description", is(itemResponseDto.getDescription())))
                .andExpect(jsonPath("$[0].available", is(itemResponseDto.getAvailable())))
                .andExpect(jsonPath("$[0].owner.id", is(ownerId), Long.class))
                .andExpect(jsonPath("$[0].request.id", is(requestId), Long.class))
                .andExpect(jsonPath("$[0].lastBooking.id", is(20L), Long.class))
                .andExpect(jsonPath("$[0].nextBooking.id", is(30L), Long.class));
    }

    @Test
    void getItemById() throws Exception {
        when(itemService.getItemById(Mockito.anyLong(), Mockito.anyLong()))
                .thenReturn(itemResponseDto);

        mvc.perform(get("/items/{itemId}", itemId)
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(itemResponseDto.getId()), Long.class))
                .andExpect(jsonPath("$.name", is(itemResponseDto.getName())))
                .andExpect(jsonPath("$.description", is(itemResponseDto.getDescription())))
                .andExpect(jsonPath("$.available", is(itemResponseDto.getAvailable())))
                .andExpect(jsonPath("$.owner.id", is(ownerId), Long.class))
                .andExpect(jsonPath("$.request.id", is(requestId), Long.class));
    }

    @Test
    void getItemByText() throws Exception {
        when(itemService.getItemsByText("Дрель"))
                .thenReturn(List.of(itemResponseDto));

        mvc.perform(get("/items/search")
                        .param("text", "Дрель")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(itemResponseDto.getId()), Long.class))
                .andExpect(jsonPath("$[0].name", is(itemResponseDto.getName())));
    }

    @Test
    void getItemByBlankTextReturnsEmptyList() throws Exception {
        mvc.perform(get("/items/search")
                        .param("text", "   ")
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void addItem() throws Exception {
        when(itemService.addItem(Mockito.any(RequestItemDto.class), Mockito.anyLong()))
                .thenReturn(itemResponseDto);

        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", userId)
                        .content(mapper.writeValueAsString(requestItemDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(itemResponseDto.getId()), Long.class))
                .andExpect(jsonPath("$.name", is(itemResponseDto.getName())))
                .andExpect(jsonPath("$.description", is(itemResponseDto.getDescription())))
                .andExpect(jsonPath("$.available", is(itemResponseDto.getAvailable())))
                .andExpect(jsonPath("$.owner.id", is(ownerId), Long.class))
                .andExpect(jsonPath("$.request.id", is(requestId), Long.class));
    }

    @Test
    void updateItem() throws Exception {
        when(itemService.updateItem( Mockito.any(RequestItemDto.class), Mockito.anyLong(),Mockito.anyLong()))
                .thenReturn(itemResponseDto);

        mvc.perform(patch("/items/{itemId}", itemId)
                        .header("X-Sharer-User-Id", userId)
                        .content(mapper.writeValueAsString(requestItemDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(itemResponseDto.getId()), Long.class))
                .andExpect(jsonPath("$.name", is(itemResponseDto.getName())))
                .andExpect(jsonPath("$.description", is(itemResponseDto.getDescription())))
                .andExpect(jsonPath("$.available", is(itemResponseDto.getAvailable())));
    }

    @Test
    void deleteItem() throws Exception {
        mvc.perform(delete("/items/{itemId}", itemId)
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        Mockito.verify(itemService, Mockito.times(1))
                .deleteItem(itemId);
    }

    @Test
    void addNewComment() throws Exception {
        when(itemService.addNewComment(Mockito.anyLong(), Mockito.anyLong(), Mockito.any(CommentDto.class)))
                .thenReturn(commentDto);

        mvc.perform(post("/items/{itemId}/comment", itemId)
                        .header("X-Sharer-User-Id", userId)
                        .content(mapper.writeValueAsString(commentDto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text", is(commentDto.getText())));
    }
}