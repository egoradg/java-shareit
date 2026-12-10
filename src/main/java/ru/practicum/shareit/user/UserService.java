package ru.practicum.shareit.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;

    public List<UserDto> findAll() {
        return repo.findAll().stream()
                .map(UserMapper::toUserDto)
                .toList();
    }

    public UserDto findById(Long userId) {
        User user = getUserById(userId);
        log.debug("Пользователь найден: " + user);
        return UserMapper.toUserDto(user);
    }

    public UserDto create(UserDto newUser) {
        log.info("Попытка создать пользователя");

        if (newUser.getEmail().isEmpty() || newUser.getEmail().isBlank())
            throw new BadArgumentException("Email не может быть пустым");
        if (repo.findByEmail(newUser.getEmail()).isPresent())
            throw new ConflictException("Этот email уже используеться");

        if (newUser.getName().isEmpty() || newUser.getName().isBlank())
            throw new BadArgumentException("Имя не может быть пустым");

        User createdUser = repo.save(UserMapper.toUser(newUser));
        log.info("Пользователь создан: " + createdUser);
        return UserMapper.toUserDto(createdUser);
    }

    public UserDto update(Long userId, UserDto newUser) {
        log.info("Попытка изменить пользователя");

        User userToUpdate = getUserById(userId);

        if (newUser.getName() != null && !newUser.getName().isBlank())
            userToUpdate.setName(newUser.getName());

        if (newUser.getEmail() != null && !newUser.getEmail().isBlank()) {
            if (repo.findByEmail(newUser.getEmail()).isPresent())
                throw new ConflictException("Этот email уже используеться");
            userToUpdate.setEmail(newUser.getEmail());
        }

        User updatedUser = repo.save(userToUpdate);
        log.info("Пользователь обновлён: " + updatedUser);
        return UserMapper.toUserDto(updatedUser);
    }

    public void delete(Long userId) {
        log.info("Попытка удалить пользователя");
        repo.deleteById(userId);
        log.info("Пользователь с id: " + userId + " удалён");
    }

    private User getUserById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Пользователя с id = " + id + " нет"));
    }
}
