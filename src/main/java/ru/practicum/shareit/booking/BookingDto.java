package ru.practicum.shareit.booking;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;
import ru.practicum.shareit.ValidationGroups;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

/**
 * TODO Sprint add-bookings.
 */
@Data
@AllArgsConstructor
public class BookingDto {
    @Null(groups = ValidationGroups.CreateGroup.class)
    private long id;

    @NotNull(groups = ValidationGroups.CreateGroup.class)
    @FutureOrPresent(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private LocalDateTime start;

    @NotNull(groups = ValidationGroups.CreateGroup.class)
    @FutureOrPresent(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private LocalDateTime end;

    @NotNull(groups = ValidationGroups.CreateGroup.class)
    private Item item;

    @Null(groups = ValidationGroups.CreateGroup.class)
    private User booker;

    @Null(groups = {ValidationGroups.CreateGroup.class, ValidationGroups.UpdateGroup.class})
    private BookingStatus status;

    //@Null
    //private String review;
}
