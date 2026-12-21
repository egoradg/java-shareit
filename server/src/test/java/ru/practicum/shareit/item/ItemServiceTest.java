package ru.practicum.shareit.item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.itemrequest.ItemRequest;
import ru.practicum.shareit.itemrequest.ItemRequestMapper;
import ru.practicum.shareit.itemrequest.ItemRequestService;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.eq;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {
    @Mock
    private ItemRepository repo;

    @Mock
    private UserService userService;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ItemRequestService requestService;

    @InjectMocks
    private ItemServiceImpl service;

    private User user;
    private UserDto userDto;
    private User booker;
    private UserDto bookerDto;
    private Item item;
    private ItemDto itemDto;
    private RequestItemDto requestItemDto;
    private Booking booking;
    private Comment comment;
    private CommentDto commentDto;
    private ItemRequest request;
    private ItemRequestDto requestDto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Глеб");
        user.setEmail("user@example.com");

        userDto = UserMapper.toUserDto(user);

        booker = new User();
        booker.setId(2L);
        booker.setName("Иван");
        booker.setEmail("Ivan@example.com");

        bookerDto = UserMapper.toUserDto(booker);

        item = new Item();
        item.setId(2L);
        item.setName("Молоток");
        item.setDescription("Крепкий молоток");
        item.setAvailable(true);
        item.setOwner(user);
        item.setRequest(request);

        itemDto = ItemMapper.toItemDto(item, null, null);

        requestItemDto = new RequestItemDto();
        requestItemDto.setName("Дрель");
        requestItemDto.setDescription("Мощная дрель");
        requestItemDto.setAvailable(true);


        booking = new Booking();
        booking.setId(1L);
        booking.setStart(LocalDateTime.now().minusDays(2));
        booking.setEnd(LocalDateTime.now().minusDays(1));
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStatus(BookingStatus.APPROVED);

        comment = new Comment();
        comment.setId(1L);
        comment.setText("Отличная дрель");
        comment.setItem(item);
        comment.setAuthor(booker);
        comment.setCreated(LocalDateTime.now());

        commentDto = CommentMapper.toCommentDto(comment);

        request = new ItemRequest();
        request.setId(1L);
        request.setDescription("Нужна дрель");
        request.setRequestor(booker);
        request.setCreated(LocalDateTime.now());

        requestDto = ItemRequestMapper.toItemRequestDto(request, null);
    }

    ;

    @Test
    void getItemByIdWhenUserIsOwner() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(anyLong()))
                .thenReturn(List.of(comment));
        when(bookingRepository.findAllByItemIdInAndStatusOrderByStartAsc(anyList(), eq(BookingStatus.APPROVED)))
                .thenReturn(List.of(booking));

        ItemDto result = service.getItemById(item.getId(), user.getId());

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getName(), is(item.getName()));
        assertThat(result.getDescription(), is(item.getDescription()));
        assertThat(result.getAvailable(), is(item.getAvailable()));
        assertThat(result.getComments().size(), is(1));
        assertThat(result.getComments().getFirst().getId(), is(comment.getId()));

        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, times(1)).findAllByItemId(item.getId());
        verify(bookingRepository, times(1))
                .findAllByItemIdInAndStatusOrderByStartAsc(List.of(item.getId()), BookingStatus.APPROVED);
    }

    @Test
    void getItemByIdWhenUserIsNotOwner() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(anyLong()))
                .thenReturn(List.of(comment));

        ItemDto result = service.getItemById(item.getId(), booker.getId());

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getName(), is(item.getName()));
        assertThat(result.getComments().size(), is(1));

        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, times(1)).findAllByItemId(item.getId());
        verify(bookingRepository, never())
                .findAllByItemIdInAndStatusOrderByStartAsc(anyList(), any(BookingStatus.class));
    }

    @Test
    void getItemByIdWhenUserIdIsNull() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(commentRepository.findAllByItemId(anyLong()))
                .thenReturn(List.of());

        ItemDto result = service.getItemById(item.getId(), null);

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getComments().size(), is(0));

        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, times(1)).findAllByItemId(item.getId());
        verify(bookingRepository, never())
                .findAllByItemIdInAndStatusOrderByStartAsc(anyList(), any(BookingStatus.class));
    }

    @Test
    void getItemByIdWhenItemNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.getItemById(item.getId(), user.getId()));

        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, never()).findAllByItemId(anyLong());
    }

    @Test
    void getItemsByUserId() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.findByOwnerId(anyLong()))
                .thenReturn(List.of(item));
        when(bookingRepository.findAllByItemIdInAndStatusOrderByStartAsc(anyList(), eq(BookingStatus.APPROVED)))
                .thenReturn(List.of(booking));

        List<ItemDto> result = service.getItemsByUserId(user.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(item.getId()));
        assertThat(result.getFirst().getName(), is(item.getName()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, times(1)).findByOwnerId(user.getId());
        verify(bookingRepository, times(1))
                .findAllByItemIdInAndStatusOrderByStartAsc(List.of(item.getId()), BookingStatus.APPROVED);
    }

    @Test
    void getItemsByUserIdWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.getItemsByUserId(user.getId()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, never()).findByOwnerId(anyLong());
    }

    @Test
    void addItem() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.save(any(Item.class)))
                .thenReturn(item);

        ItemDto result = service.addItem(requestItemDto, user.getId());

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getName(), is(item.getName()));
        assertThat(result.getDescription(), is(item.getDescription()));
        assertThat(result.getAvailable(), is(item.getAvailable()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, times(1)).save(any(Item.class));
        verify(requestService, never()).getRequestById(anyLong());
    }

    @Test
    void addItemWithRequestId() {
        requestItemDto.setRequestId(requestDto.getId());

        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(requestService.getRequestById(anyLong()))
                .thenReturn(requestDto);
        when(repo.save(any(Item.class)))
                .thenReturn(item);

        ItemDto result = service.addItem(requestItemDto, user.getId());

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getName(), is(item.getName()));

        verify(userService, times(1)).findById(user.getId());
        verify(requestService, times(1)).getRequestById(requestDto.getId());
        verify(repo, times(1)).save(any(Item.class));
    }

    @Test
    void addItemWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.addItem(requestItemDto, user.getId()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, never()).save(any(Item.class));
    }

    @Test
    void updateItem() {
        RequestItemDto updateDto = new RequestItemDto();
        updateDto.setName("Новая дрель");
        updateDto.setDescription("Очень мощная дрель");
        updateDto.setAvailable(false);

        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(repo.save(any(Item.class)))
                .thenReturn(item);

        ItemDto result = service.updateItem(updateDto, item.getId(), user.getId());

        assertThat(result.getId(), is(item.getId()));
        assertThat(result.getName(), is(updateDto.getName()));
        assertThat(result.getDescription(), is(updateDto.getDescription()));
        assertThat(result.getAvailable(), is(updateDto.getAvailable()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(repo, times(1)).save(any(Item.class));
    }

    @Test
    void updateItemWhenUserIsNotOwner() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));

        assertThrows(BadArgumentException.class,
                () -> service.updateItem(requestItemDto, item.getId(), booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(repo, never()).save(any(Item.class));
    }

    @Test
    void updateItemWhenItemNotFound() {
        when(userService.findById(anyLong()))
                .thenReturn(userDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.updateItem(requestItemDto, item.getId(), user.getId()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(repo, never()).save(any(Item.class));
    }

    @Test
    void updateItemWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.updateItem(requestItemDto, item.getId(), user.getId()));

        verify(userService, times(1)).findById(user.getId());
        verify(repo, never()).findById(anyLong());
        verify(repo, never()).save(any(Item.class));
    }

    @Test
    void getItemsByText() {
        when(repo.findByText(anyString()))
                .thenReturn(List.of(item));

        List<ItemDto> result = service.getItemsByText("дрель");

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(item.getId()));
        assertThat(result.getFirst().getName(), is(item.getName()));

        verify(repo, times(1)).findByText("дрель");
    }

    @Test
    void getItemsByTextWhenNothingFound() {
        when(repo.findByText(anyString()))
                .thenReturn(List.of());

        List<ItemDto> result = service.getItemsByText("несуществующая вещь");

        assertThat(result.size(), is(0));

        verify(repo, times(1)).findByText("несуществующая вещь");
    }

    @Test
    void deleteItem() {
        service.deleteItem(item.getId());

        verify(repo, times(1)).deleteById(item.getId());
    }

    @Test
    void addNewComment() {
        CommentDto newComment = new CommentDto();
        newComment.setText("Отличная дрель");

        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(bookingRepository.findByItemIdAndBookerIdAndStatus(anyLong(), anyLong(), eq(BookingStatus.APPROVED)))
                .thenReturn(Optional.of(booking));
        when(commentRepository.save(any(Comment.class)))
                .thenReturn(comment);

        CommentDto result = service.addNewComment(booker.getId(), item.getId(), newComment);

        assertThat(result.getId(), is(comment.getId()));
        assertThat(result.getText(), is(comment.getText()));
        assertThat(result.getAuthorName(), is(comment.getAuthor().getName()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(bookingRepository, times(1))
                .findByItemIdAndBookerIdAndStatus(item.getId(), booker.getId(), BookingStatus.APPROVED);
        verify(commentRepository, times(1)).save(any(Comment.class));
    }

    @Test
    void addNewCommentWhenBookingNotFound() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(bookingRepository.findByItemIdAndBookerIdAndStatus(anyLong(), anyLong(), eq(BookingStatus.APPROVED)))
                .thenReturn(Optional.empty());

        assertThrows(BadArgumentException.class,
                () -> service.addNewComment(booker.getId(), item.getId(), commentDto));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void addNewCommentWhenBookingNotEnded() {
        Booking activeBooking = new Booking();
        activeBooking.setId(2L);
        activeBooking.setStart(LocalDateTime.now().minusDays(1));
        activeBooking.setEnd(LocalDateTime.now().plusDays(1));
        activeBooking.setItem(item);
        activeBooking.setBooker(booker);
        activeBooking.setStatus(BookingStatus.APPROVED);

        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(item));
        when(bookingRepository.findByItemIdAndBookerIdAndStatus(anyLong(), anyLong(), eq(BookingStatus.APPROVED)))
                .thenReturn(Optional.of(activeBooking));

        assertThrows(BadArgumentException.class,
                () -> service.addNewComment(booker.getId(), item.getId(), commentDto));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void addNewCommentWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.addNewComment(booker.getId(), item.getId(), commentDto));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, never()).findById(anyLong());
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void addNewCommentWhenItemNotFound() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.addNewComment(booker.getId(), item.getId(), commentDto));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findById(item.getId());
        verify(commentRepository, never()).save(any(Comment.class));
    }
}