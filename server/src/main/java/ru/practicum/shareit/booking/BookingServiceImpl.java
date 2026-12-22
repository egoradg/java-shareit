package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingCreateRequest;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {
    private final BookingRepository repo;
    private final UserService userService;
    private final ItemService itemService;

    @Override
    public BookingDto findById(Long bookingId, Long userId) {
        Booking booking = getBookingById(bookingId);
        log.debug("Бронирование найдено: " + booking);
        if (!Objects.equals(booking.getBooker().getId(), userId)
                && !Objects.equals(booking.getItem().getOwner().getId(), userId))
            throw new BadArgumentException("Только владелец или арендатор может смотреть бронирование");
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public BookingDto create(BookingCreateRequest newBooking, Long userId) {
        log.info("Попытка создать бронирование");
        User user = UserMapper.toUser(userService.findById(userId));
        Item item = ItemMapper.toItem(itemService.getItemById(newBooking.getItemId(), null));
        if (!item.getAvailable())
            throw new BadArgumentException("Вы не можете забронировать эту вещь так," +
                    " как она сейчас не доступна для бронирования");

        Booking currentBooking = repo.findByItemIdAndStatus(item.getId(), BookingStatus.APPROVED);

        if (currentBooking != null && currentBooking.getEnd().isAfter(newBooking.getStart())) {
            throw new BadArgumentException("Вы не можете забронировать эту вещь так, как она уже забронирована до "
                    + currentBooking.getEnd());
        }

        Booking toCreate = BookingMapper.createRequestToBooking(newBooking);

        toCreate.setStatus(BookingStatus.WAITING);
        toCreate.setItem(item);
        toCreate.setBooker(user);

        Booking createdBooking = repo.save(toCreate);
        log.info("Добавлено новое бронирование:\n" + createdBooking);
        return BookingMapper.toBookingDto(createdBooking);
    }

    @Override
    public BookingDto confirmStatus(Long bookingId, Long userId, Boolean approved) {
        log.info("Попытка изменить статус бронирования");

        Booking oldBooking = getBookingById(bookingId);
        ItemDto item = itemService.getItemById(oldBooking.getItem().getId(), null);

        if (!Objects.equals(item.getOwner().getId(), userId) && !Objects.equals(oldBooking.getBooker().getId(), userId))
            throw new BadArgumentException("Только владелец или арендатор может изменять статус бронирования");
        userService.findById(userId);

        BookingStatus status = oldBooking.getStatus();

        if (Objects.equals(userId, oldBooking.getBooker().getId()) && oldBooking.getStatus() == BookingStatus.WAITING) {
            status = BookingStatus.CANCELED;
        } else if (item.getOwner().getId().equals(userId)) {
            if (oldBooking.getStatus() == BookingStatus.WAITING)
                status = approved ? BookingStatus.APPROVED : BookingStatus.REJECTED;
        } else {
            throw new BadArgumentException("Только владелец может изменять статус бронирования");
        }
        oldBooking.setStatus(status);

        repo.setStatus(bookingId, status);
        log.info("Бронирование с id: " + bookingId + " переведено в статус: " + status);
        return BookingMapper.toBookingDto(oldBooking);
    }

    @Override
    public void delete(Long bookingId) {
        log.info("Попытка удалить бронирование");
        repo.deleteById(bookingId);
        log.info("Бронирование удалено");
    }

    @Override
    public List<BookingDto> findAllByUser(String state, Long userId) {
        userService.findById(userId);
        if (state == null) return repo.findAllByBookerId(userId).stream()
                .map(BookingMapper::toBookingDto)
                .toList();

        List<Booking> bookings;
        LocalDateTime now = LocalDateTime.now();

        switch (state) {
            case "CURRENT": {
                bookings = repo.findAllByBookerIdAndStatusAndStartIsBeforeAndEndIsAfter(userId,
                        BookingStatus.APPROVED, now, now);
                break;
            }
            case "PAST": {
                bookings = repo.findAllByBookerIdAndStatusAndEndIsBefore(userId, BookingStatus.APPROVED, LocalDateTime.now());
                break;
            }
            case "FUTURE": {
                bookings = repo.findAllByBookerIdAndStatusAndStartIsAfter(userId, BookingStatus.APPROVED, now);
                break;
            }
            case "WAITING": {
                bookings = repo.findAllByBookerIdAndStatus(userId, BookingStatus.WAITING);
                break;
            }
            case "REJECTED": {
                bookings = repo.findAllByBookerIdAndStatus(userId, BookingStatus.REJECTED);
                break;
            }
            default: {
                bookings = repo.findAllByBookerId(userId);
            }
        }

        return bookings.stream()
                .map(BookingMapper::toBookingDto)
                .sorted((o1, o2) -> o2.getStart().compareTo(o1.getStart()))
                .toList();
    }

    @Override
    public List<BookingDto> getAllUserBookings(String state, Long userId) {
        userService.findById(userId);

        if (state == null) return repo.findAllByBookerId(userId).stream()
                .map(BookingMapper::toBookingDto)
                .toList();

        List<Booking> bookings;
        LocalDateTime now = LocalDateTime.now();

        switch (state) {
            case "CURRENT": {
                bookings = repo.findAllByItemOwnerIdAndStatusAndStartIsBeforeAndEndIsAfter(userId,
                        BookingStatus.APPROVED, now, now);
                break;
            }
            case "PAST": {
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, BookingStatus.CANCELED);
                break;
            }
            case "FUTURE": {
                bookings = repo.findAllByItemOwnerIdAndStatusAndStartIsAfter(userId, BookingStatus.APPROVED, now);
                break;
            }
            case "WAITING": {
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, BookingStatus.WAITING);
                break;
            }
            case "REJECTED": {
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, BookingStatus.REJECTED);
                break;
            }
            default: {
                bookings = repo.findAllByItemOwnerId(userId);
            }
        }

        return bookings.stream()
                .map(BookingMapper::toBookingDto)
                .sorted((o1, o2) -> o2.getStart().compareTo(o1.getStart()))
                .toList();
    }

    private Booking getBookingById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("бронирования с id = " + id + " нет"));
    }
}
