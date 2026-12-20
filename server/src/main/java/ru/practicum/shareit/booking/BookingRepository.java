package ru.practicum.shareit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.dto.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Booking findByItemIdAndStatus(Long id, BookingStatus status);

    @Modifying
    @Transactional
    @Query("update Booking b set b.status = :status where b.id = :id")
    void setStatus(@Param("id") Long id, @Param("status") BookingStatus status);

    List<Booking> findAllByBookerId(Long userId);

    List<Booking> findAllByBookerIdAndStatus(Long userId, BookingStatus status);

    List<Booking> findAllByBookerIdAndStatusAndStartIsBeforeAndEndIsAfter(Long userId, BookingStatus status,
                                                                          LocalDateTime now, LocalDateTime noww);

    List<Booking> findAllByBookerIdAndStatusAndStartIsAfter(Long userId, BookingStatus status, LocalDateTime now);

    List<Booking> findAllByItemOwnerId(Long userId);

    List<Booking> findAllByItemOwnerIdAndStatus(Long userId, BookingStatus status);

    List<Booking> findAllByItemOwnerIdAndStatusAndStartIsAfter(Long userId, BookingStatus status, LocalDateTime now);

    List<Booking> findAllByItemOwnerIdAndStatusAndStartIsBeforeAndEndIsAfter(Long userId, BookingStatus status,
                                                                             LocalDateTime now, LocalDateTime now1);

    List<Booking> findAllByItemIdInAndStatusOrderByStartAsc(List<Long> itemIds, BookingStatus status);

    Optional<Booking> findByItemIdAndBookerIdAndStatus(Long itemId, Long userId, BookingStatus status);

    List<Booking> findAllByBookerIdAndStatusAndEndIsBefore(Long userId, BookingStatus bookingStatus, LocalDateTime now);
}
