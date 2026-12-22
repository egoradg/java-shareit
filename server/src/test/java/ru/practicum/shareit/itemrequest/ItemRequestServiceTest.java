package ru.practicum.shareit.itemrequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRequestServiceTest {
    @Mock
    private RequestRepository repo;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ItemRequestServiceImpl service;

    private User user;
    private UserDto userDto;
    private ItemRequest request;
    private ItemRequestDto requestDto;
    private Item item;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john.doe@mail.com");

        userDto = UserMapper.toUserDto(user);

        request = new ItemRequest();
        request.setId(1L);
        request.setDescription("Нужна дрель");
        request.setRequestor(user);
        request.setCreated(LocalDateTime.now());

        requestDto = ItemRequestMapper.toItemRequestDto(request, null);

        item = new Item();
        item.setId(2L);
        item.setName("Молоток");
        item.setDescription("Крепкий молоток");
        item.setAvailable(true);
        item.setOwner(user);
        item.setRequest(request);
    }

    @Test
    void getRequestById() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(request));
        when(itemRepository.findByRequestId(anyLong()))
                .thenReturn(List.of(item));

        ItemRequestDto result = service.getRequestById(requestDto.getId());

        assertThat(result.getId(), is(requestDto.getId()));
        assertThat(result.getDescription(), is(requestDto.getDescription()));
        assertThat(result.getItems().size(), is(1));
        assertThat(result.getItems().getFirst().getId(), is(item.getId()));
        assertThat(result.getItems().getFirst().getName(), is(item.getName()));

        verify(repo, times(1)).findById(requestDto.getId());
        verify(itemRepository, times(1)).findByRequestId(requestDto.getId());
    }

    @Test
    void getRequestByIdWhenRequestNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.getRequestById(requestDto.getId()));

        verify(repo, times(1)).findById(requestDto.getId());
        verify(itemRepository, never()).findByRequestId(anyLong());
    }

    @Test
    void getAllRequests() {
        when(repo.findAllByRequestorIdNotInOrderByCreatedDesc(Mockito.anyList()))
                .thenReturn(List.of(request));

        List<ItemRequestDto> result = service.getAllRequests(user.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(requestDto.getId()));
        assertThat(result.getFirst().getDescription(), is(requestDto.getDescription()));
        assertThat(result.getFirst().getItems(), is(nullValue()));

        verify(repo, times(1)).findAllByRequestorIdNotInOrderByCreatedDesc(List.of(user.getId()));
    }

    @Test
    void getUserRequests() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.findAllByRequestorIdOrderByCreatedDesc(anyLong()))
                .thenReturn(List.of(request));
        when(itemRepository.findAllByRequestIdInAndAvailable(anyList(), anyBoolean()))
                .thenReturn(List.of(item));

        List<ItemRequestDto> result = service.getUserRequests(userDto.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(requestDto.getId()));
        assertThat(result.getFirst().getDescription(), is(requestDto.getDescription()));
        assertThat(result.getFirst().getItems().size(), is(1));
        assertThat(result.getFirst().getItems().getFirst().getId(), is(item.getId()));

        verify(userService, times(1)).findById(userDto.getId());
        verify(repo, times(1)).findAllByRequestorIdOrderByCreatedDesc(userDto.getId());
        verify(itemRepository, times(1))
                .findAllByRequestIdInAndAvailable(anyList(), eq(true));
    }

    @Test
    void getUserRequestsWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.getUserRequests(userDto.getId()));

        verify(userService, times(1)).findById(userDto.getId());
        verify(repo, never()).findAllByRequestorIdOrderByCreatedDesc(anyLong());
        verify(itemRepository, never()).findAllByRequestIdInAndAvailable(anyList(), anyBoolean());
    }

    @Test
    void getUserRequestsWhenNoItemsForRequest() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.findAllByRequestorIdOrderByCreatedDesc(anyLong()))
                .thenReturn(List.of(request));
        when(itemRepository.findAllByRequestIdInAndAvailable(anyList(), anyBoolean()))
                .thenReturn(List.of());

        List<ItemRequestDto> result = service.getUserRequests(userDto.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(requestDto.getId()));
        assertThat(result.getFirst().getItems().size(), is(0));

        verify(userService, times(1)).findById(userDto.getId());
        verify(repo, times(1)).findAllByRequestorIdOrderByCreatedDesc(userDto.getId());
        verify(itemRepository, times(1))
                .findAllByRequestIdInAndAvailable(anyList(), eq(true));
    }

    @Test
    void create() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.save(any(ItemRequest.class)))
                .thenReturn(request);

        ItemRequestDto result = service.create(userDto.getId(), requestDto);

        assertThat(result.getId(), is(requestDto.getId()));
        assertThat(result.getDescription(), is(requestDto.getDescription()));
        assertThat(result.getItems(), is(nullValue()));

        verify(userService, times(1)).findById(userDto.getId());
        verify(repo, times(1)).save(any(ItemRequest.class));
    }

    @Test
    void createWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.create(userDto.getId(), requestDto));

        verify(userService, times(1)).findById(userDto.getId());
        verify(repo, never()).save(any(ItemRequest.class));
    }

    @Test
    void updateRequest() {
        ItemRequestDto updateDto = new ItemRequestDto();
        updateDto.setId(1L);
        updateDto.setDescription("Нужна новая дрель");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(request));
        when(repo.save(any(ItemRequest.class)))
                .thenReturn(request);

        ItemRequestDto result = service.updateRequest(requestDto.getId(), updateDto);

        assertThat(result.getId(), is(requestDto.getId()));
        assertThat(result.getDescription(), is(updateDto.getDescription()));
        assertThat(result.getItems(), is(nullValue()));

        verify(repo, times(1)).findById(requestDto.getId());
        verify(repo, times(1)).save(any(ItemRequest.class));
    }

    @Test
    void updateRequestWhenDescriptionIsBlank() {
        ItemRequestDto updateDto = new ItemRequestDto();
        updateDto.setId(1L);
        updateDto.setDescription("    ");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(request));
        when(repo.save(any(ItemRequest.class)))
                .thenReturn(request);

        ItemRequestDto result = service.updateRequest(requestDto.getId(), updateDto);

        assertThat(result.getId(), is(requestDto.getId()));
        assertThat(result.getDescription(), is(request.getDescription()));

        verify(repo, times(1)).findById(requestDto.getId());
        verify(repo, times(1)).save(any(ItemRequest.class));
    }

    @Test
    void updateRequestWhenRequestNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.updateRequest(requestDto.getId(), requestDto));

        verify(repo, times(1)).findById(requestDto.getId());
        verify(repo, never()).save(any(ItemRequest.class));
    }

    @Test
    void delete() {
        service.delete(requestDto.getId());

        verify(repo, times(1)).deleteById(requestDto.getId());
    }
}