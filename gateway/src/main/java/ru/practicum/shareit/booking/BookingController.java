package ru.practicum.shareit.booking;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;

@RestController
@RequestMapping(path = "/bookings")
@RequiredArgsConstructor
@Slf4j
@Validated
public class BookingController {
	private final BookingClient bookingClient;

	@GetMapping
	public ResponseEntity<Object> getBookings(
			@RequestHeader("X-Sharer-User-Id") @Positive long userId,
			@RequestParam(name = "state", defaultValue = "all") String stateParam) {
		BookingState state = BookingState.from(stateParam)
				.orElseThrow(() -> new IllegalArgumentException("Неизвестный статус: " + stateParam));

		log.info("получение бронирований state {}, userId={}", stateParam, userId);
		return bookingClient.getBookings(userId, state);
	}

	@GetMapping("/owner")
	public ResponseEntity<Object> getAllUserBookings(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@RequestParam(name = "state", defaultValue = "all") String stateParam) {
		BookingState state = BookingState.from(stateParam)
				.orElseThrow(() -> new IllegalArgumentException("Неизвестный статус: " + stateParam));

		log.info("Получение бронирований пользователя userId={}, state={}", userId, state);
		return bookingClient.getAllUserBookings(state.name(), userId);
	}

	@GetMapping("/{bookingId}")
	public ResponseEntity<Object> getBooking(
			@RequestHeader("X-Sharer-User-Id") @Positive long userId,
			@PathVariable @Positive Long bookingId) {
		log.info("получение бронирования {}, userId={}", bookingId, userId);
		return bookingClient.getBooking(userId, bookingId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<Object> bookItem(
			@RequestHeader("X-Sharer-User-Id") long userId,
			@RequestBody @Valid BookItemRequestDto requestDto) {
		log.info("Добавление бронирования {}, userId={}", requestDto, userId);
		return bookingClient.bookItem(userId, requestDto);
	}

	@PatchMapping("/{bookingId}")
	public ResponseEntity<Object> updateBookingStatus(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@PathVariable @Positive Long bookingId,
			@RequestParam @NotNull Boolean approved) {
		log.info("Подтверждение бронирования {}, userId={}, approved={}", bookingId, userId, approved);
		return bookingClient.approveBooking(userId, bookingId, approved);
	}

	@DeleteMapping("/{bookingId}")
	public ResponseEntity<Object> deleteBooking(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@PathVariable @Positive Long bookingId) {
		log.info("Удаление бронирования {}, userId={}", bookingId, userId);
		return bookingClient.deleteBooking(userId, bookingId);
	}
}
