package ru.practicum.shareit.user;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UserMapperTest {
    private User user;
    private UserDto dto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Иван");
        user.setEmail("user@example.com");

        dto = new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    @Test
    void toUserDtoTest() {
        UserDto newDto = UserMapper.toUserDto(user);

        Assertions.assertEquals(dto, newDto);
    }

    @Test
    void toUserTest() {
        User newUser = UserMapper.toUser(dto);

        Assertions.assertEquals(user.getId(), newUser.getId());
        Assertions.assertEquals(user.getName(), newUser.getName());
        Assertions.assertEquals(user.getEmail(), newUser.getEmail());
    }
}