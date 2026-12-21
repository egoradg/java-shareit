package ru.practicum.shareit.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository repo;

    @InjectMocks
    private UserService service;

    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john.doe@mail.com");

        userDto = new UserDto(
                1L,
                "John",
                "john.doe@mail.com");
    }

    @Test
    void findAll() {
        when(repo.findAll())
                .thenReturn(List.of(user));

        List<UserDto> result = service.findAll();

        assertThat(result.size(), is(1));
        assertThat(result.getFirst().getId(), is(userDto.getId()));
        assertThat(result.getFirst().getName(), is(userDto.getName()));
        assertThat(result.getFirst().getEmail(), is(userDto.getEmail()));

        verify(repo, times(1)).findAll();
    }

    @Test
    void findById() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(user));

        UserDto result = service.findById(userDto.getId());

        assertThat(result.getId(), is(userDto.getId()));
        assertThat(result.getName(), is(userDto.getName()));
        assertThat(result.getEmail(), is(userDto.getEmail()));

        verify(repo, times(1)).findById(userDto.getId());
    }

    @Test
    void findByIdWhenUserNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.findById(userDto.getId()));

        verify(repo, times(1)).findById(userDto.getId());
    }

    @Test
    void create() {
        when(repo.findByEmail(any(String.class)))
                .thenReturn(Optional.empty());
        when(repo.save(any(User.class)))
                .thenReturn(user);

        UserDto result = service.create(userDto);

        assertThat(result.getId(), is(userDto.getId()));
        assertThat(result.getName(), is(userDto.getName()));
        assertThat(result.getEmail(), is(userDto.getEmail()));

        verify(repo, times(1)).findByEmail(userDto.getEmail());
        verify(repo, times(1)).save(any(User.class));
    }

    @Test
    void createWhenEmailAlreadyExists() {
        when(repo.findByEmail(any(String.class)))
                .thenReturn(Optional.of(user));

        assertThrows(ConflictException.class,
                () -> service.create(userDto));

        verify(repo, times(1)).findByEmail(userDto.getEmail());
        verify(repo, never()).save(any(User.class));
    }

    @Test
    void update() {
        UserDto updateDto = new UserDto(
                1L,
                "John Updated",
                "john.updated@mail.com");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(user));
        when(repo.findByEmail(any(String.class)))
                .thenReturn(Optional.empty());
        when(repo.save(any(User.class)))
                .thenReturn(user);

        UserDto result = service.update(userDto.getId(), updateDto);

        assertThat(result.getId(), is(userDto.getId()));
        assertThat(result.getName(), is(updateDto.getName()));
        assertThat(result.getEmail(), is(updateDto.getEmail()));

        verify(repo, times(1)).findById(userDto.getId());
        verify(repo, times(1)).findByEmail(updateDto.getEmail());
        verify(repo, times(1)).save(any(User.class));
    }

    @Test
    void updateWhenUserNotFound() {
        when(repo.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.update(userDto.getId(), userDto));

        verify(repo, never()).save(any(User.class));
    }

    @Test
    void updateWhenEmailAlreadyExists() {
        UserDto updateDto = new UserDto(
                1L,
                "John Updated",
                "existing@mail.com");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(user));
        when(repo.findByEmail(any(String.class)))
                .thenReturn(Optional.of(user));

        assertThrows(ConflictException.class,
                () -> service.update(userDto.getId(), updateDto));

        verify(repo, never()).save(any(User.class));
    }

    @Test
    void updateWhenNameIsBlank() {
        UserDto updateDto = new UserDto(
                1L,
                "   ",
                "john.updated@mail.com");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(user));
        when(repo.findByEmail(any(String.class)))
                .thenReturn(Optional.empty());
        when(repo.save(any(User.class)))
                .thenReturn(user);

        UserDto result = service.update(userDto.getId(), updateDto);

        assertThat(result.getName(), is(user.getName()));
        assertThat(result.getEmail(), is(updateDto.getEmail()));

        verify(repo, times(1)).save(any(User.class));
    }

    @Test
    void updateWhenEmailIsBlank() {
        UserDto updateDto = new UserDto(
                1L,
                "John Updated",
                "   ");

        when(repo.findById(anyLong()))
                .thenReturn(Optional.of(user));
        when(repo.save(any(User.class)))
                .thenReturn(user);

        UserDto result = service.update(userDto.getId(), updateDto);

        assertThat(result.getName(), is(updateDto.getName()));
        assertThat(result.getEmail(), is(user.getEmail()));

        verify(repo, times(1)).save(any(User.class));
    }

    @Test
    void delete() {
        service.delete(userDto.getId());

        verify(repo, times(1)).deleteById(userDto.getId());
    }
}