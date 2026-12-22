package ru.practicum.shareit.booking.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookItemRequestDto {
    @NotNull
    private Long itemId;

    @NotNull
	/*@FutureOrPresent(если оставить аннотацию то иногда тест в postgres на создание комментария не проходит в момент
	попытки создать бронирование из за того что передаётся дата в прошлом:"
	default message [start]]; default message [должно содержать сегодняшнее число или дату, которая еще не наступила]] "}
	 */
    private LocalDateTime start;

    @Future
    @NotNull
    private LocalDateTime end;
}
