package ru.practicum.shareit.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.item.ItemDto;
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
    public BookingDto findById(Long bookingId) {
        Booking booking = getBookingById(bookingId);
        log.debug("Бронирование найдено: " + booking);
        return BookingMapper.toBookingDto(booking);
    }

    @Override
    public BookingDto create(BookingCreateRequest newBooking, Long userId) {
        User user = UserMapper.toUser(userService.findById(userId));
        Item item = ItemMapper.toItem(itemService.getItemById(newBooking.getItemId()));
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
        System.out.println(userId);
        Booking oldBooking = getBookingById(bookingId);
        System.out.println(oldBooking);
        ItemDto item = itemService.getItemById(oldBooking.getItem().getId());
        System.out.println(item);

        if (!Objects.equals(item.getOwner().getId(), userId) && !Objects.equals(oldBooking.getBooker().getId(), userId))
            throw new BadArgumentException("Только владелец или арендатор может изменять статус бронирования");
        userService.findById(userId);

        BookingStatus status = oldBooking.getStatus();

        if (userId == oldBooking.getBooker().getId() && oldBooking.getStatus() == BookingStatus.WAITING) {
            status = BookingStatus.CANCELED;
        } else if (item.getOwner().getId().equals(userId)) {
            if (oldBooking.getStatus() == BookingStatus.WAITING)
                status = approved ? BookingStatus.APPROVED : BookingStatus.REJECTED;
            if (oldBooking.getStatus() == BookingStatus.APPROVED) {
                status = BookingStatus.CANCELED;
                //repo.saveReview(bookingId, review);
            }
        } else {
            throw new BadArgumentException("Только владелец может изменять статус бронирования");
        }
        oldBooking.setStatus(status);

        repo.setStatus(bookingId, status);
        log.info("Бронирование с id: " + bookingId + " переведено в статус: " + status);
        return BookingMapper.toBookingDto(oldBooking);
    }

    @Override
    public BookingDto update(Long bookingId, Long userId, BookingDto newBooking) {
        userService.findById(userId);
        Booking oldBooking = getBookingById(bookingId);
        if (oldBooking.getBooker().getId() != userId)
            throw new BadArgumentException("Только владелец может изменять своё бронирование");

        if (newBooking.getStart() != null)
            oldBooking.setStart(newBooking.getStart());

        if (newBooking.getEnd() != null)
            oldBooking.setEnd(newBooking.getEnd());

        Booking updatedBooking = repo.save(oldBooking);
        log.info("Бронирование изменено: " + updatedBooking);
        return BookingMapper.toBookingDto(updatedBooking);
    }

    @Override
    public void delete(Long bookingId) {
        repo.deleteById(bookingId);
        log.info("Бронирование удалено");
    }

    @Override
    public List<BookingDto> findAllByUser(String state, Long userId) {
        userService.findById(userId);
        if (state == null) return repo.findAllByBookerId(userId).stream()
                .map(BookingMapper::toBookingDto)
                .toList();

        BookingStatus status;
        List<Booking> bookings;
        LocalDateTime now = LocalDateTime.now();

        switch (state) {
            case "CURRENT": {
                status = BookingStatus.APPROVED;
                bookings = repo.findAllByBookerIdAndStatusAndStartIsBeforeAndEndIsAfter(userId, status, now, now);
                break;
            }
            case "PAST": {
                status = BookingStatus.CANCELED;
                bookings = repo.findAllByBookerIdAndStatus(userId, status);
                break;
            }
            case "FUTURE": {
                status = BookingStatus.APPROVED;
                bookings = repo.findAllByBookerIdAndStatusAndStartIsAfter(userId, status, now);
                break;
            }
            case "WAITING": {
                status = BookingStatus.WAITING;
                bookings = repo.findAllByBookerIdAndStatus(userId, status);
                break;
            }
            case "REJECTED": {
                status = BookingStatus.REJECTED;
                bookings = repo.findAllByBookerIdAndStatus(userId, status);
                break;
            }
            default: {
                bookings = repo.findAllByBookerId(userId);
            }
        }

        return bookings.stream()
                .map(BookingMapper::toBookingDto)
                .toList();
    }

    @Override
    public List<BookingDto> getAllUserBookings(String state, Long userId) {
        userService.findById(userId);

        if (state == null) return repo.findAllByBookerId(userId).stream()
                .map(BookingMapper::toBookingDto)
                .toList();

        BookingStatus status;
        List<Booking> bookings;
        LocalDateTime now = LocalDateTime.now();

        switch (state) {
            case "CURRENT": {
                status = BookingStatus.APPROVED;
                bookings = repo.findAllByItemOwnerIdAndStatusAndStartIsBeforeAndEndIsAfter(userId, status, now, now);
                break;
            }
            case "PAST": {
                status = BookingStatus.CANCELED;
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, status);
                break;
            }
            case "FUTURE": {
                status = BookingStatus.APPROVED;
                bookings = repo.findAllByItemOwnerIdAndStatusAndStartIsAfter(userId, status, now);
                break;
            }
            case "WAITING": {
                status = BookingStatus.WAITING;
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, status);
                break;
            }
            case "REJECTED": {
                status = BookingStatus.REJECTED;
                bookings = repo.findAllByItemOwnerIdAndStatus(userId, status);
                break;
            }
            default: {
                bookings = repo.findAllByItemOwnerId(userId);
            }
        }
        System.out.println(bookings);

        return bookings.stream()
                .map(BookingMapper::toBookingDto)
                .toList();
    }

    private Booking getBookingById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("бронирования с id = " + id + " нет"));
    }
}
