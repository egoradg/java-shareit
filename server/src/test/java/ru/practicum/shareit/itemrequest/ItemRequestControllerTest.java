package ru.practicum.shareit.itemrequest;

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
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.itemrequest.dto.RequestAnswer;
import ru.practicum.shareit.user.User;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ItemRequestControllerTest {
    @Mock
    private ItemRequestService service;

    @InjectMocks
    private ItemRequestController controller;

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private MockMvc mvc;

    private final long userId = 1L;
    private final long requestId = 10L;
    private final long itemId = 100L;

    private final User user = new User();
    private final RequestAnswer answer = new RequestAnswer();

    private final ItemRequestDto dto = new ItemRequestDto();
    private final ItemRequestDto responseDto = new ItemRequestDto();

    @BeforeEach
    void setUp() {
        user.setId(userId);
        answer.setId(itemId);
        mvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();

        dto.setDescription("Нужна дрель");

        responseDto.setId(requestId);
        responseDto.setDescription("Нужна дрель");
        responseDto.setRequestor(user);
        responseDto.setCreated(LocalDateTime.now());
        responseDto.setItems(List.of(answer));
    }

    @Test
    void getAllRequests() throws Exception {
        when(service.getAllRequests())
                .thenReturn(List.of(responseDto));

        mvc.perform(get("/requests/all")
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is(responseDto.getId()), Long.class))
                .andExpect(jsonPath("$[0].description", is(responseDto.getDescription())))
                .andExpect(jsonPath("$[0].requestor.id", is(responseDto.getRequestor().getId()), Long.class))
                .andExpect(jsonPath("$[0].created")
                        .value(responseDto.getCreated().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andExpect(jsonPath("$[0].items[0].id", is(itemId), Long.class));
    }

    @Test
    void getUserRequests() throws Exception {
        when(service.getUserRequests(userId))
                .thenReturn(List.of(responseDto));

        mvc.perform(get("/requests")
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is(responseDto.getId()), Long.class))
                .andExpect(jsonPath("$[0].description", is(responseDto.getDescription())))
                .andExpect(jsonPath("$[0].requestor.id", is(responseDto.getRequestor().getId()), Long.class))
                .andExpect(jsonPath("$[0].created")
                        .value(responseDto.getCreated().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andExpect(jsonPath("$[0].items[0].id", is(itemId), Long.class));
    }

    @Test
    void getRequestById() throws Exception {
        when(service.getRequestById(requestId))
                .thenReturn(responseDto);

        mvc.perform(get("/requests/{requestId}", requestId)
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(responseDto.getId()), Long.class))
                .andExpect(jsonPath("$.description", is(responseDto.getDescription())))
                .andExpect(jsonPath("$.requestor.id", is(responseDto.getRequestor().getId()), Long.class))
                .andExpect(jsonPath("$.created")
                        .value(responseDto.getCreated().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andExpect(jsonPath("$.items[0].id", is(itemId), Long.class));
    }

    @Test
    void createRequest() throws Exception {
        when(service.create(Mockito.anyLong(), Mockito.any(ItemRequestDto.class)))
                .thenReturn(responseDto);

        mvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", userId)
                        .content(mapper.writeValueAsString(dto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(responseDto.getId()), Long.class))
                .andExpect(jsonPath("$.description", is(responseDto.getDescription())))
                .andExpect(jsonPath("$.requestor.id", is(responseDto.getRequestor().getId()), Long.class))
                .andExpect(jsonPath("$.created")
                        .value(responseDto.getCreated().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
    }

    @Test
    void updateRequest() throws Exception {
        when(service.updateRequest(Mockito.anyLong(), Mockito.any(ItemRequestDto.class)))
                .thenReturn(responseDto);

        mvc.perform(patch("/requests/{requestId}", requestId)
                        .header("X-Sharer-User-Id", userId)
                        .content(mapper.writeValueAsString(dto))
                        .characterEncoding(StandardCharsets.UTF_8)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(responseDto.getId()), Long.class))
                .andExpect(jsonPath("$.description", is(responseDto.getDescription())))
                .andExpect(jsonPath("$.requestor.id", is(responseDto.getRequestor().getId()), Long.class))
                .andExpect(jsonPath("$.created")
                        .value(responseDto.getCreated().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
                .andExpect(jsonPath("$.items[0].id", is(itemId), Long.class));
    }

    @Test
    void deleteRequest() throws Exception {
        mvc.perform(delete("/requests/{requestId}", requestId)
                        .header("X-Sharer-User-Id", userId)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        Mockito.verify(service, Mockito.times(1))
                .delete(requestId);
    }
}