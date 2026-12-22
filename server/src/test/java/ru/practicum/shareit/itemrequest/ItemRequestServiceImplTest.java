package ru.practicum.shareit.itemrequest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.itemrequest.dto.ItemRequestDto;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.util.List;

import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@Transactional
@TestPropertySource(locations = "/application-test.properties")
class ItemRequestServiceImplTest {
    @Autowired
    private EntityManager em;

    @Autowired
    private ItemRequestService service;

    @Autowired
    private UserService userService;

    @Test
    void createRequest() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        ItemRequestDto requestDto = makeRequestDto("Нужна дрель");

        service.create(createdUser.getId(), requestDto);

        TypedQuery<ItemRequest> query = em.createQuery(
                "Select r from ItemRequest r where r.description = :description", ItemRequest.class);
        ItemRequest request = query.setParameter("description", requestDto.getDescription())
                .getSingleResult();

        assertThat(request.getId(), notNullValue());
        assertThat(request.getDescription(), equalTo(requestDto.getDescription()));
        assertThat(request.getRequestor().getId(), equalTo(createdUser.getId()));
        assertThat(request.getCreated(), notNullValue());
    }

    @Test
    void getAllRequests() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        List<ItemRequestDto> sourceRequests = List.of(
                makeRequestDto("Нужна дрель"),
                makeRequestDto("Нужен молоток"),
                makeRequestDto("Нужна отвёртка")
        );

        for (ItemRequestDto dto : sourceRequests) {
            service.create(createdUser.getId(), dto);
        }
        em.flush();

        List<ItemRequestDto> targetRequests = service.getAllRequests(createdUser.getId() + 1);

        assertThat(targetRequests, hasSize(sourceRequests.size()));
        for (ItemRequestDto sourceRequest : sourceRequests) {
            assertThat(targetRequests, hasItem(allOf(
                    hasProperty("id", notNullValue()),
                    hasProperty("description", equalTo(sourceRequest.getDescription()))
            )));
        }
    }

    @Test
    void getUserRequests() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        List<ItemRequestDto> sourceRequests = List.of(
                makeRequestDto("Нужна дрель"),
                makeRequestDto("Нужен молоток")
        );

        for (ItemRequestDto dto : sourceRequests) {
            service.create(createdUser.getId(), dto);
        }
        em.flush();

        List<ItemRequestDto> targetRequests = service.getUserRequests(createdUser.getId());

        assertThat(targetRequests, hasSize(sourceRequests.size()));
        for (ItemRequestDto sourceRequest : sourceRequests) {
            assertThat(targetRequests, hasItem(allOf(
                    hasProperty("id", notNullValue()),
                    hasProperty("description", equalTo(sourceRequest.getDescription()))
            )));
        }
    }

    @Test
    void getRequestById() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        ItemRequestDto requestDto = makeRequestDto("Нужна дрель");
        ItemRequestDto createdRequest = service.create(createdUser.getId(), requestDto);

        ItemRequestDto foundRequest = service.getRequestById(createdRequest.getId());

        assertThat(foundRequest.getId(), equalTo(createdRequest.getId()));
        assertThat(foundRequest.getDescription(), equalTo(requestDto.getDescription()));
    }

    @Test
    void updateRequest() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        ItemRequestDto requestDto = makeRequestDto("Нужна дрель");
        ItemRequestDto createdRequest = service.create(createdUser.getId(), requestDto);

        ItemRequestDto newRequestDto = makeRequestDto("Нужен перфоратор");
        service.updateRequest(createdRequest.getId(), newRequestDto);

        TypedQuery<ItemRequest> query = em.createQuery(
                "Select r from ItemRequest r where r.id = :id", ItemRequest.class);
        ItemRequest updatedRequest = query.setParameter("id", createdRequest.getId())
                .getSingleResult();

        assertThat(updatedRequest.getId(), notNullValue());
        assertThat(updatedRequest.getDescription(), equalTo(newRequestDto.getDescription()));
    }

    @Test
    void deleteRequest() {
        UserDto userDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdUser = userService.create(userDto);

        ItemRequestDto requestDto = makeRequestDto("Нужна дрель");
        ItemRequestDto createdRequest = service.create(createdUser.getId(), requestDto);

        TypedQuery<ItemRequest> query = em.createQuery(
                "Select r from ItemRequest r where r.id = :id", ItemRequest.class);
        ItemRequest request = query.setParameter("id", createdRequest.getId())
                .getSingleResult();

        assertThat(request, notNullValue());

        service.delete(createdRequest.getId());

        List<ItemRequest> requests = query.setParameter("id", createdRequest.getId())
                .getResultList();
        assertThat(requests, is(empty()));
    }

    @Test
    void getRequestByIdWithAnswers() {
        UserDto ownerDto = makeUserDto("Пётр", "some@email.com");
        UserDto createdOwner = userService.create(ownerDto);

        UserDto answererDto = makeUserDto("Иван", "ivan@email.com");
        UserDto createdAnswerer = userService.create(answererDto);

        ItemRequestDto requestDto = makeRequestDto("Нужна дрель");
        ItemRequestDto createdRequest = service.create(createdOwner.getId(), requestDto);

        Item item = new Item();
        item.setName("Дрель");
        item.setDescription("Хорошая дрель");
        item.setAvailable(true);
        item.setOwner(UserMapper.toUser(createdAnswerer));

        TypedQuery<ItemRequest> requestQuery = em.createQuery(
                "Select r from ItemRequest r where r.id = :id", ItemRequest.class);
        ItemRequest requestEntity = requestQuery.setParameter("id", createdRequest.getId())
                .getSingleResult();

        item.setRequest(requestEntity);
        em.persist(item);
        em.flush();

        ItemRequestDto foundRequest = service.getRequestById(createdRequest.getId());

        assertThat(foundRequest.getId(), equalTo(createdRequest.getId()));
        assertThat(foundRequest.getDescription(), equalTo(requestDto.getDescription()));
        assertThat(foundRequest.getItems(), hasSize(1));
        assertThat(foundRequest.getItems().getFirst().getName(), equalTo("Дрель"));
    }

    private UserDto makeUserDto(String name, String email) {
        UserDto dto = new UserDto();
        dto.setName(name);
        dto.setEmail(email);
        return dto;
    }

    private ItemRequestDto makeRequestDto(String description) {
        ItemRequestDto dto = new ItemRequestDto();
        dto.setDescription(description);
        return dto;
    }
}