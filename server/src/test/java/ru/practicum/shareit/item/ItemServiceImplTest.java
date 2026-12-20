package ru.practicum.shareit.item;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
@TestPropertySource(locations = "/application-test.properties")
class ItemServiceImplTest {
    @Autowired
    private EntityManager em;

    @Autowired
    private ItemService service;

    @Autowired
    private UserService userService;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void addItem() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));

        RequestItemDto itemDto = makeItemDto("Дрель", "Хорошая дрель", true);

        service.addItem(itemDto, owner.getId());

        TypedQuery<Item> query = em.createQuery(
                "Select i from Item i where i.name = :name", Item.class);
        Item item = query.setParameter("name", itemDto.getName())
                .getSingleResult();

        assertThat(item.getId(), notNullValue());
        assertThat(item.getName(), equalTo(itemDto.getName()));
        assertThat(item.getDescription(), equalTo(itemDto.getDescription()));
        assertThat(item.getAvailable(), equalTo(itemDto.getAvailable()));
        assertThat(item.getOwner().getId(), equalTo(owner.getId()));
    }

    @Test
    void getItemByIdForOwner() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        RequestItemDto itemDto = makeItemDto("Дрель", "Хорошая дрель", true);
        ItemDto created = service.addItem(itemDto, owner.getId());

        ItemDto found = service.getItemById(created.getId(), owner.getId());

        assertThat(found.getId(), equalTo(created.getId()));
        assertThat(found.getName(), equalTo(itemDto.getName()));
    }

    @Test
    void getItemByIdNotForOwner() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        RequestItemDto itemDto = makeItemDto("Дрель", "Хорошая дрель", true);
        ItemDto item = service.addItem(itemDto, owner.getId());

        ItemDto savedItem = service.getItemById(item.getId(), user.getId());

        assertThat(savedItem.getId(), equalTo(item.getId()));
        assertThat(savedItem.getName(), equalTo(itemDto.getName()));
    }

    @Test
    void getItemByIdNotFound() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));

        assertThrows(NotFoundException.class,
                () -> service.getItemById(999L, owner.getId()));
    }

    @Test
    void getItemsByUserId() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));

        List<RequestItemDto> sourceItems = List.of(
                makeItemDto("Дрель", "Хорошая дрель", true),
                makeItemDto("Молоток", "Тяжёлый молоток", true),
                makeItemDto("Отвёртка", "Крестовая", false)
        );
        for (RequestItemDto dto : sourceItems) {
            service.addItem(dto, owner.getId());
        }
        em.flush();

        List<ItemDto> items = service.getItemsByUserId(owner.getId());

        assertThat(items, hasSize(sourceItems.size()));
        for (RequestItemDto sourceItem : sourceItems) {
            assertThat(items, hasItem(allOf(
                    hasProperty("id", notNullValue()),
                    hasProperty("name", equalTo(sourceItem.getName())),
                    hasProperty("description", equalTo(sourceItem.getDescription()))
            )));
        }
    }

    @Test
    void updateItem() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        RequestItemDto itemDto = makeItemDto("Дрель", "Хорошая дрель", true);
        ItemDto created = service.addItem(itemDto, owner.getId());

        RequestItemDto newItem = makeItemDto("Перфоратор", "Мощный перфоратор", false);
        service.updateItem(newItem, created.getId(), owner.getId());

        TypedQuery<Item> query = em.createQuery(
                "Select i from Item i where i.id = :id", Item.class);
        Item updatedItem = query.setParameter("id", created.getId())
                .getSingleResult();

        assertThat(updatedItem.getName(), equalTo(newItem.getName()));
        assertThat(updatedItem.getDescription(), equalTo(newItem.getDescription()));
        assertThat(updatedItem.getAvailable(), equalTo(newItem.getAvailable()));
    }

    @Test
    void updateItemNotOwner() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto created = service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        assertThrows(BadArgumentException.class,
                () -> service.updateItem(makeItemDto("Перфоратор", "Мощный", false),
                        created.getId(), user.getId()));
    }

    @Test
    void getItemsByText() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());
        service.addItem(makeItemDto("Молоток", "Тяжёлый молоток", true), owner.getId());
        em.flush();

        List<ItemDto> found = service.getItemsByText("дрель");

        assertThat(found, hasSize(1));
        assertThat(found.getFirst().getName(), equalTo("Дрель"));
    }

    @Test
    void deleteItem() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        ItemDto created = service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        TypedQuery<Item> query = em.createQuery(
                "Select i from Item i where i.id = :id", Item.class);
        Item item = query.setParameter("id", created.getId())
                .getSingleResult();
        assertThat(item, notNullValue());

        service.deleteItem(created.getId());

        List<Item> items = query.setParameter("id", created.getId())
                .getResultList();
        assertThat(items, is(empty()));
    }

    @Test
    void addNewComment() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        createBooking(item.getId(), user.getId(),
                LocalDateTime.now().minusDays(2),
                LocalDateTime.now().minusDays(1));

        CommentDto commentDto = new CommentDto();
        commentDto.setText("Отличная дрель!");

        service.addNewComment(user.getId(), item.getId(), commentDto);

        TypedQuery<Comment> query = em.createQuery(
                "Select c from Comment c where c.item.id = :itemId", Comment.class);
        Comment comment = query.setParameter("itemId", item.getId())
                .getSingleResult();

        assertThat(comment.getId(), notNullValue());
        assertThat(comment.getText(), equalTo(commentDto.getText()));
        assertThat(comment.getAuthor().getId(), equalTo(user.getId()));
        assertThat(comment.getCreated(), notNullValue());
    }

    @Test
    void addNewCommentWithoutBooking() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        CommentDto commentDto = new CommentDto();
        commentDto.setText("Отличная дрель!");

        assertThrows(BadArgumentException.class,
                () -> service.addNewComment(user.getId(), item.getId(), commentDto));
    }

    @Test
    void addNewCommentBeforeBookingEnds() {
        UserDto owner = userService.create(makeUserDto("Пётр", "some@email.com"));
        UserDto user = userService.create(makeUserDto("Иван", "ivan@email.com"));
        ItemDto item = service.addItem(makeItemDto("Дрель", "Хорошая дрель", true), owner.getId());

        createBooking(item.getId(), user.getId(),
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1));

        CommentDto commentDto = new CommentDto();
        commentDto.setText("Отличная дрель!");

        assertThrows(BadArgumentException.class,
                () -> service.addNewComment(user.getId(), item.getId(), commentDto));
    }

    private void createBooking(Long itemId, Long userId,
                               LocalDateTime start, LocalDateTime end) {
        Item item = em.find(Item.class, itemId);
        User user = UserMapper.toUser(userService.findById(userId));

        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStart(start);
        booking.setEnd(end);
        booking.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(booking);
        em.flush();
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
}