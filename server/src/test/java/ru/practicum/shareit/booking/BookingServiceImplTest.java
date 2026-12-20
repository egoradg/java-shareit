package ru.practicum.shareit.booking;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@TestPropertySource(locations = "/application-test.properties")
class BookingServiceImplTest {
    @Autowired
    private EntityManager em;

    @Autowired
    private BookingService service;

    @Autowired
    private UserService userService;

    @Autowired
    private ItemService itemService;

    @Test
    void createBooking() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingCreateRequest request = makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2));

        BookingDto created = service.create(request, user.getId());

        TypedQuery<Booking> query = em.createQuery(
                "Select b from Booking b where b.id = :id", Booking.class);
        Booking booking = query.setParameter("id", created.getId())
                .getSingleResult();

        assertThat(booking.getId(), notNullValue());
        assertThat(booking.getStatus(), equalTo(BookingStatus.WAITING));
        assertThat(booking.getItem().getId(), equalTo(item.getId()));
        assertThat(booking.getBooker().getId(), equalTo(user.getId()));
        assertThat(booking.getStart(), equalTo(request.getStart()));
        assertThat(booking.getEnd(), equalTo(request.getEnd()));
    }

    @Test
    void createBookingItemNotAvailable() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", false), owner.getId());

        BookingCreateRequest request = makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2));

        assertThrows(BadArgumentException.class,
                () -> service.create(request, user.getId()));
    }

    @Test
    void createBookingAlreadyBooked() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user1 = userService.create(makeUserDto("Иван", "ivan@email.com"));
        UserDto user2 = userService.create(makeUserDto("Василий", "vasilii@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        createApprovedBooking(item.getId(), user1.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(5));

        BookingCreateRequest request = makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(3));

        assertThrows(BadArgumentException.class,
                () -> service.create(request, user2.getId()));
    }

    @Test
    void findByIdByUser() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        BookingDto found = service.findById(created.getId(), user.getId());

        assertThat(found.getId(), equalTo(created.getId()));
        assertThat(found.getItem().getId(), equalTo(item.getId()));
    }

    @Test
    void findByIdByOwner() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        BookingDto found = service.findById(created.getId(), owner.getId());

        assertThat(found.getId(), equalTo(created.getId()));
    }

    @Test
    void findByIdByAnotherUser() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        UserDto anotherUser = userService.create(makeUserDto("Василий", "vasilii@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        assertThrows(BadArgumentException.class,
                () -> service.findById(created.getId(), anotherUser.getId()));
    }

    @Test
    void findByIdNotFound() {
        UserDto user = userService.create(makeUserDto("Пётр", "some@email.com"));

        assertThrows(NotFoundException.class,
                () -> service.findById(999L, user.getId()));
    }

    @Test
    void confirmStatusApprove() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        service.confirmStatus(created.getId(), owner.getId(), true);

        TypedQuery<Booking> query = em.createQuery(
                "Select b from Booking b where b.id = :id", Booking.class);
        Booking booking = query.setParameter("id", created.getId())
                .getSingleResult();

        assertThat(booking.getStatus(), equalTo(BookingStatus.APPROVED));
    }

    @Test
    void confirmStatusReject() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        service.confirmStatus(created.getId(), owner.getId(), false);

        TypedQuery<Booking> query = em.createQuery(
                "Select b from Booking b where b.id = :id", Booking.class);
        Booking booking = query.setParameter("id", created.getId())
                .getSingleResult();

        assertThat(booking.getStatus(), equalTo(BookingStatus.REJECTED));
    }

    @Test
    void confirmStatusCancelByUser() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        service.confirmStatus(created.getId(), user.getId(), false);

        TypedQuery<Booking> query = em.createQuery(
                "Select b from Booking b where b.id = :id", Booking.class);
        Booking booking = query.setParameter("id", created.getId())
                .getSingleResult();

        assertThat(booking.getStatus(), equalTo(BookingStatus.CANCELED));
    }

    @Test
    void confirmStatusByAnotherUser() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        UserDto anotherUser = userService.create(makeUserDto("Василий", "vasilii@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        assertThrows(BadArgumentException.class,
                () -> service.confirmStatus(created.getId(), anotherUser.getId(), true));
    }

    @Test
    void deleteBooking() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(
                makeBookingRequest(item.getId(), LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)),
                user.getId());

        TypedQuery<Booking> query = em.createQuery(
                "Select b from Booking b where b.id = :id", Booking.class);
        Booking booking = query.setParameter("id", created.getId())
                .getSingleResult();
        assertThat(booking, notNullValue());

        service.delete(created.getId());

        List<Booking> bookings = query.setParameter("id", created.getId())
                .getResultList();
        assertThat(bookings, is(empty()));
    }

    @Test
    void findAllByUserWithoutState() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item1 = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());
        ItemDto item2 = itemService.addItem(makeItemDto("Молоток", "Тяжёлый молоток", true), owner.getId());

        service.create(makeBookingRequest(item1.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        service.create(makeBookingRequest(item2.getId(),
                LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(4)), user.getId());
        em.flush();

        List<BookingDto> bookings = service.findAllByUser(null, user.getId());

        assertThat(bookings, hasSize(2));
    }

    @Test
    void findAllByUserWaiting() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        em.flush();

        List<BookingDto> bookings = service.findAllByUser("WAITING", user.getId());

        assertThat(bookings, hasSize(1));
        assertThat(bookings.getFirst().getStatus(), equalTo(BookingStatus.WAITING));
    }

    @Test
    void findAllByUserRejected() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        service.confirmStatus(created.getId(), owner.getId(), false);
        em.flush();

        List<BookingDto> bookings = service.findAllByUser("REJECTED", user.getId());

        assertThat(bookings, hasSize(1));
        assertThat(bookings.getFirst().getStatus(), equalTo(BookingStatus.REJECTED));
    }

    @Test
    void findAllByUserFuture() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        service.confirmStatus(created.getId(), owner.getId(), true);
        em.flush();

        List<BookingDto> bookings = service.findAllByUser("FUTURE", user.getId());

        assertThat(bookings, hasSize(1));
    }

    @Test
    void findAllByUserPast() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        createApprovedBooking(item.getId(), user.getId(),
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().minusDays(1));
        em.flush();

        List<BookingDto> bookings = service.findAllByUser("PAST", user.getId());

        assertThat(bookings, hasSize(1));
    }

    @Test
    void findAllByUserCurrent() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        createApprovedBooking(item.getId(), user.getId(),
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1));
        em.flush();

        List<BookingDto> bookings = service.findAllByUser("CURRENT", user.getId());

        assertThat(bookings, hasSize(1));
    }

    @Test
    void getAllUserBookingsWithoutState() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        em.flush();

        List<BookingDto> bookings = service.getAllUserBookings(null, user.getId());

        assertThat(bookings, hasSize(1));
    }

    @Test
    void getAllUserBookingsWaiting() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        em.flush();

        List<BookingDto> bookings = service.getAllUserBookings("WAITING", owner.getId());

        assertThat(bookings, hasSize(1));
        assertThat(bookings.getFirst().getStatus(), equalTo(BookingStatus.WAITING));
    }

    @Test
    void getAllUserBookingsRejected() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        BookingDto created = service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());

        service.confirmStatus(created.getId(), owner.getId(), false);
        em.flush();

        List<BookingDto> bookings = service.getAllUserBookings("REJECTED", owner.getId());

        assertThat(bookings, hasSize(1));
    }

    @Test
    void getAllUserBookingsFuture() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = itemService.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());
        BookingDto created = service.create(makeBookingRequest(item.getId(),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2)), user.getId());
        service.confirmStatus(created.getId(), owner.getId(), true);
        em.flush();

        List<BookingDto> bookings = service.getAllUserBookings("FUTURE", owner.getId());

        assertThat(bookings, hasSize(1));
    }

    private void createApprovedBooking(Long itemId, Long userId,
                                       LocalDateTime start, LocalDateTime end) {
        Item item = em.find(Item.class, itemId);
        User user = UserMapper.toUser(userService.findById(userId));

        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStart(start);
        booking.setEnd(end);
        booking.setStatus(BookingStatus.APPROVED);
        em.persist(booking);
    }

    private UserDto makeUserDto(String name, String email) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(email);
        return dto;
    }

    private RequestItemDto makeItemDto(String name, String description, Boolean available) {
        RequestItemDto dto = new RequestItemDto();
        dto.setName(name);
        dto.setDescription(description);
        dto.setAvailable(available);
        return dto;
    }

    private BookingCreateRequest makeBookingRequest(Long itemId,
                                                    LocalDateTime start,
                                                    LocalDateTime end) {
        BookingCreateRequest request = new BookingCreateRequest();
        request.setItemId(itemId);
        request.setStart(start);
        request.setEnd(end);
        return request;
    }
}