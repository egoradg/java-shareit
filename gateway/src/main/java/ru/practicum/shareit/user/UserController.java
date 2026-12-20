package ru.practicum.shareit.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.ValidationGroups;
import ru.practicum.shareit.user.dto.UserDto;

@RestController
@RequestMapping(path = "/users")
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserController {
    private final UserClient client;

    @GetMapping
    public ResponseEntity<Object> getAllUsers() {
        log.info("Get all users");
        return client.getAllUsers();
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Object> getUserById(
            @PathVariable @Positive Long userId) {
        log.info("Get user {}", userId);
        return client.getUserById(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Object> addNewUser(
            @RequestBody @NotNull @Validated(ValidationGroups.CreateGroup.class) UserDto newUser) {
        log.info("Create user {}", newUser);
        return client.createUser(newUser);
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<Object> updateUser(
            @PathVariable @NotNull @Positive Long userId,
            @RequestBody @NotNull @Validated(ValidationGroups.UpdateGroup.class) UserDto newUser) {
        log.info("Update user {}, {}", userId, newUser);
        return client.updateUser(userId, newUser);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Object> deleteUser(
            @PathVariable @Positive Long userId) {
        log.info("Delete user {}", userId);
        return client.deleteUser(userId);
    }
}