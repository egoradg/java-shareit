package ru.practicum.shareit.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock
    private BookingRepository repo;

    @Mock
    private UserService userService;

    @Mock
    private ItemService itemService;

    @InjectMocks
    private BookingServiceImpl service;

    private User owner;
    private UserDto ownerDto;
    private User booker;
    private UserDto bookerDto;
    private Item item;
    private ItemDto itemDto;
    private Booking booking;
    private BookingDto bookingDto;
    private BookingCreateRequest createRequest;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setName("Глеб");
        owner.setEmail("owner@example.com");
        ownerDto = UserMapper.toUserDto(owner);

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
        item.setOwner(owner);
        itemDto = ItemMapper.toItemDto(item, null, null);

        booking = new Booking();
        booking.setId(1L);
        booking.setStart(LocalDateTime.now().minusDays(2));
        booking.setEnd(LocalDateTime.now().minusDays(1));
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStatus(BookingStatus.APPROVED);
        bookingDto = BookingMapper.toBookingDto(booking);

        createRequest = new BookingCreateRequest();
        createRequest.setItemId(item.getId());
        createRequest.setStart(LocalDateTime.now().plusDays(1));
        createRequest.setEnd(LocalDateTime.now().plusDays(2));
    }

    @Test
    void findByIdWhenUserIsBooker() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(booking));

        BookingDto result = service.findById(booking.getId(), booker.getId());

        assertThat(result.getId(), is(bookingDto.getId()));
        assertThat(result.getStatus(), is(bookingDto.getStatus()));

        verify(repo, times(1)).findById(booking.getId());
    }

    @Test
    void findByIdWhenUserIsOwner() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(booking));

        BookingDto result = service.findById(booking.getId(), owner.getId());

        assertThat(result.getId(), is(bookingDto.getId()));
        assertThat(result.getStatus(), is(bookingDto.getStatus()));

        verify(repo, times(1)).findById(booking.getId());
    }

    @Test
    void findByIdWhenUserIsAnotherUser() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(booking));

        assertThrows(BadArgumentException.class,
                () -> service.findById(booking.getId(), 999L));

        verify(repo, times(1)).findById(booking.getId());
    }

    @Test
    void findByIdWhenBookingNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.findById(booking.getId(), booker.getId()));

        verify(repo, times(1)).findById(booking.getId());
    }

    @Test
    void create() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);
        when(repo.findByItemIdAndStatus(anyLong(), eq(BookingStatus.APPROVED)))
                .thenReturn(null);
        when(repo.save(any(Booking.class)))
                .thenReturn(booking);

        BookingDto result = service.create(createRequest, booker.getId());

        assertThat(result.getId(), is(bookingDto.getId()));
        assertThat(result.getStatus(), is(BookingStatus.APPROVED));

        verify(userService, times(1)).findById(booker.getId());
        verify(itemService, times(1)).getItemById(createRequest.getItemId(), null);
        verify(repo, times(1)).findByItemIdAndStatus(createRequest.getItemId(), BookingStatus.APPROVED);
        verify(repo, times(1)).save(any(Booking.class));
    }

    @Test
    void createWhenItemNotAvailable() {
        ItemDto unavailableItem = new ItemDto();
        unavailableItem.setId(item.getId());
        unavailableItem.setName(item.getName());
        unavailableItem.setDescription(item.getDescription());
        unavailableItem.setAvailable(false);
        unavailableItem.setOwner(ownerDto);

        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(unavailableItem);

        assertThrows(BadArgumentException.class,
                () -> service.create(createRequest, booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(itemService, times(1)).getItemById(createRequest.getItemId(), null);
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void createWhenItemAlreadyBooked() {
        Booking currentBooking = new Booking();
        currentBooking.setId(2L);
        currentBooking.setStart(LocalDateTime.now().minusDays(1));
        currentBooking.setEnd(LocalDateTime.now().plusDays(3));
        currentBooking.setItem(item);
        currentBooking.setBooker(booker);
        currentBooking.setStatus(BookingStatus.APPROVED);

        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);
        when(repo.findByItemIdAndStatus(anyLong(), eq(BookingStatus.APPROVED)))
                .thenReturn(currentBooking);

        assertThrows(BadArgumentException.class,
                () -> service.create(createRequest, booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(itemService, times(1)).getItemById(createRequest.getItemId(), null);
        verify(repo, times(1)).findByItemIdAndStatus(createRequest.getItemId(), BookingStatus.APPROVED);
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void createWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.create(createRequest, booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(itemService, never()).getItemById(anyLong(), any());
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void createWhenItemNotFound() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(itemService.getItemById(anyLong(), any()))
                .thenThrow(new NotFoundException("Вещи нет"));

        assertThrows(NotFoundException.class,
                () -> service.create(createRequest, booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(itemService, times(1)).getItemById(createRequest.getItemId(), null);
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void confirmStatusWhenOwnerApproves() {
        Booking waitingBooking = new Booking();
        waitingBooking.setId(1L);
        waitingBooking.setStart(LocalDateTime.now().plusDays(1));
        waitingBooking.setEnd(LocalDateTime.now().plusDays(2));
        waitingBooking.setItem(item);
        waitingBooking.setBooker(booker);
        waitingBooking.setStatus(BookingStatus.WAITING);

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(waitingBooking));
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);

        BookingDto result = service.confirmStatus(waitingBooking.getId(), owner.getId(), true);

        assertThat(result.getId(), is(waitingBooking.getId()));
        assertThat(result.getStatus(), is(BookingStatus.APPROVED));

        verify(repo, times(1)).findById(waitingBooking.getId());
        verify(itemService, times(1)).getItemById(waitingBooking.getItem().getId(), null);
        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).setStatus(waitingBooking.getId(), BookingStatus.APPROVED);
    }

    @Test
    void confirmStatusWhenOwnerRejects() {
        Booking waitingBooking = new Booking();
        waitingBooking.setId(1L);
        waitingBooking.setStart(LocalDateTime.now().plusDays(1));
        waitingBooking.setEnd(LocalDateTime.now().plusDays(2));
        waitingBooking.setItem(item);
        waitingBooking.setBooker(booker);
        waitingBooking.setStatus(BookingStatus.WAITING);

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(waitingBooking));
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);

        BookingDto result = service.confirmStatus(waitingBooking.getId(), owner.getId(), false);

        assertThat(result.getId(), is(waitingBooking.getId()));
        assertThat(result.getStatus(), is(BookingStatus.REJECTED));

        verify(repo, times(1)).findById(waitingBooking.getId());
        verify(itemService, times(1)).getItemById(waitingBooking.getItem().getId(), null);
        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).setStatus(waitingBooking.getId(), BookingStatus.REJECTED);
    }

    @Test
    void confirmStatusWhenBookerCancels() {
        Booking waitingBooking = new Booking();
        waitingBooking.setId(1L);
        waitingBooking.setStart(LocalDateTime.now().plusDays(1));
        waitingBooking.setEnd(LocalDateTime.now().plusDays(2));
        waitingBooking.setItem(item);
        waitingBooking.setBooker(booker);
        waitingBooking.setStatus(BookingStatus.WAITING);

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(waitingBooking));
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);

        BookingDto result = service.confirmStatus(waitingBooking.getId(), booker.getId(), null);

        assertThat(result.getId(), is(waitingBooking.getId()));
        assertThat(result.getStatus(), is(BookingStatus.CANCELED));

        verify(repo, times(1)).findById(waitingBooking.getId());
        verify(itemService, times(1)).getItemById(waitingBooking.getItem().getId(), null);
        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).setStatus(waitingBooking.getId(), BookingStatus.CANCELED);
    }

    @Test
    void confirmStatusWhenUserIsAnotherUser() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(booking));
        when(itemService.getItemById(anyLong(), any()))
                .thenReturn(itemDto);

        assertThrows(BadArgumentException.class,
                () -> service.confirmStatus(booking.getId(), 999L, true));

        verify(repo, times(1)).findById(booking.getId());
        verify(itemService, times(1)).getItemById(booking.getItem().getId(), null);
        verify(repo, never()).setStatus(anyLong(), any(BookingStatus.class));
    }

    @Test
    void confirmStatusWhenBookingNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.confirmStatus(booking.getId(), owner.getId(), true));

        verify(repo, times(1)).findById(booking.getId());
        verify(repo, never()).setStatus(anyLong(), any(BookingStatus.class));
    }

    @Test
    void delete() {
        service.delete(booking.getId());

        verify(repo, times(1)).deleteById(booking.getId());
    }

    @Test
    void findAllByUserWhenStateIsNull() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerId(anyLong()))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser(null, booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerId(booker.getId());
    }

    @Test
    void findAllByUserWhenStateIsCurrent() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerIdAndStatusAndStartIsBeforeAndEndIsAfter(
                anyLong(), eq(BookingStatus.APPROVED), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser("CURRENT", booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerIdAndStatusAndStartIsBeforeAndEndIsAfter(
                eq(booker.getId()), eq(BookingStatus.APPROVED), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void findAllByUserWhenStateIsPast() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerIdAndStatusAndEndIsBefore(
                anyLong(), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser("PAST", booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerIdAndStatusAndEndIsBefore(
                eq(booker.getId()), eq(BookingStatus.APPROVED), any(LocalDateTime.class));
    }

    @Test
    void findAllByUserWhenStateIsFuture() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerIdAndStatusAndStartIsAfter(
                anyLong(), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser("FUTURE", booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerIdAndStatusAndStartIsAfter(
                eq(booker.getId()), eq(BookingStatus.APPROVED), any(LocalDateTime.class));
    }

    @Test
    void findAllByUserWhenStateIsWaiting() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerIdAndStatus(anyLong(), eq(BookingStatus.WAITING)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser("WAITING", booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerIdAndStatus(booker.getId(), BookingStatus.WAITING);
    }

    @Test
    void findAllByUserWhenStateIsRejected() {
        when(userService.findById(anyLong()))
                .thenReturn(bookerDto);
        when(repo.findAllByBookerIdAndStatus(anyLong(), eq(BookingStatus.REJECTED)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.findAllByUser("REJECTED", booker.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, times(1)).findAllByBookerIdAndStatus(booker.getId(), BookingStatus.REJECTED);
    }

    @Test
    void findAllByUserWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.findAllByUser("ALL", booker.getId()));

        verify(userService, times(1)).findById(booker.getId());
        verify(repo, never()).findAllByBookerId(anyLong());
    }

    @Test
    void getAllUserBookingsWhenStateIsNull() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByBookerId(anyLong()))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings(null, owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByBookerId(owner.getId());
    }

    @Test
    void getAllUserBookingsWhenStateIsCurrent() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByItemOwnerIdAndStatusAndStartIsBeforeAndEndIsAfter(
                anyLong(), eq(BookingStatus.APPROVED), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings("CURRENT", owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByItemOwnerIdAndStatusAndStartIsBeforeAndEndIsAfter(
                eq(owner.getId()), eq(BookingStatus.APPROVED), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void getAllUserBookingsWhenStateIsPast() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByItemOwnerIdAndStatus(anyLong(), eq(BookingStatus.CANCELED)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings("PAST", owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByItemOwnerIdAndStatus(owner.getId(), BookingStatus.CANCELED);
    }

    @Test
    void getAllUserBookingsWhenStateIsFuture() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByItemOwnerIdAndStatusAndStartIsAfter(
                anyLong(), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings("FUTURE", owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByItemOwnerIdAndStatusAndStartIsAfter(
                eq(owner.getId()), eq(BookingStatus.APPROVED), any(LocalDateTime.class));
    }

    @Test
    void getAllUserBookingsWhenStateIsWaiting() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByItemOwnerIdAndStatus(anyLong(), eq(BookingStatus.WAITING)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings("WAITING", owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByItemOwnerIdAndStatus(owner.getId(), BookingStatus.WAITING);
    }

    @Test
    void getAllUserBookingsWhenStateIsRejected() {
        when(userService.findById(anyLong()))
                .thenReturn(ownerDto);
        when(repo.findAllByItemOwnerIdAndStatus(anyLong(), eq(BookingStatus.REJECTED)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getAllUserBookings("REJECTED", owner.getId());

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(bookingDto.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, times(1)).findAllByItemOwnerIdAndStatus(owner.getId(), BookingStatus.REJECTED);
    }

    @Test
    void getAllUserBookingsWhenUserNotFound() {
        when(userService.findById(anyLong()))
                .thenThrow(new NotFoundException("Пользователя нет"));

        assertThrows(NotFoundException.class,
                () -> service.getAllUserBookings("ALL", owner.getId()));

        verify(userService, times(1)).findById(owner.getId());
        verify(repo, never()).findAllByItemOwnerId(anyLong());
    }
}