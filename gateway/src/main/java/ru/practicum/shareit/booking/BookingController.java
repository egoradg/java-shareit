package ru.practicum.shareit.booking;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;

import java.util.List;


@Controller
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
				.orElseThrow(() -> new IllegalArgumentException("Unknown state: " + stateParam));

		log.info("Get booking with state {}, userId={}", stateParam, userId);
		return bookingClient.getBookings(userId, state);
	}

	@GetMapping("/owner")
	public ResponseEntity<Object> getAllUserBookings(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@RequestParam(name = "state", defaultValue = "all") String stateParam) {
		BookingState state = BookingState.from(stateParam)
				.orElseThrow(() -> new IllegalArgumentException("Unknown state: " + stateParam));

		log.info("Get owner bookings with userId={}, state={}", userId, state);
		return bookingClient.getAllUserBookings(state.name(), userId);
	}

	@GetMapping("/{bookingId}")
	public ResponseEntity<Object> getBooking(
			@RequestHeader("X-Sharer-User-Id") @Positive long userId,
			@PathVariable @Positive Long bookingId) {
		log.info("Get booking {}, userId={}", bookingId, userId);
		return bookingClient.getBooking(userId, bookingId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<Object> bookItem(
			@RequestHeader("X-Sharer-User-Id") long userId,
			@RequestBody @Valid BookItemRequestDto requestDto) {
		log.info("Creating booking {}, userId={}", requestDto, userId);
		return bookingClient.bookItem(userId, requestDto);
	}

	@PatchMapping("/{bookingId}")
	public ResponseEntity<Object> updateBooking(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@PathVariable @Positive Long bookingId,
			@RequestParam @NotNull Boolean approved) {
		log.info("Approve booking {}, userId={}, approved={}", bookingId, userId, approved);
		return bookingClient.approveBooking(userId, bookingId, approved);
	}

	@DeleteMapping("/{bookingId}")
	public ResponseEntity<Object> deleteBooking(
			@RequestHeader("X-Sharer-User-Id") @Positive Long userId,
			@PathVariable @Positive Long bookingId) {
		log.info("Delete booking {}, userId={}", bookingId, userId);
		return bookingClient.deleteBooking(userId, bookingId);
	}
}
