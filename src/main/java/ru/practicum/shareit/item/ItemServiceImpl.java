package ru.practicum.shareit.item;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.BadArgumentException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemWithBookingDates;
import ru.practicum.shareit.user.UserDto;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository repo;
    private final UserService userService;
    private final BookingRepository bookingRepository;

    @Override
    public ItemDto getItemById(Long id) {
        Item item = findItemById(id);
        log.debug("найдена вещь: " + item);
        return ItemMapper.toItemDto(item);
    }

    @Override
    @Transactional
    public List<ItemWithBookingDates> getItemsByUserId(Long userId) {
        userService.findById(userId);

        List<Item> items = repo.findByOwnerId(userId);

        List<Long> itemsIds = items.stream().map(Item::getId).toList();

        List<Booking> bookings =
                bookingRepository.findAllByItemIdInAndStatusOrderByStartAsc(itemsIds, BookingStatus.APPROVED);

        Map<Long, List<Booking>> bookingsWithDates = bookings.stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));

        return items.stream()
                .map(item -> ItemMapper.toItemWithDates(item, bookingsWithDates.get(item.getId())))
                .toList();
    }

    @Override
    public ItemDto addItem(ItemDto item, Long userId) {
        UserDto owner = userService.findById(userId);
        item.setOwner(UserMapper.toUser(owner));

        Item createdItem = repo.save(ItemMapper.toItem(item));

        log.info("Вещь добавлена:\n" + createdItem);
        return ItemMapper.toItemDto(createdItem);
    }

    @Override
    public ItemDto updateItem(ItemDto newItem, Long itemId, Long userId) {
        userService.findById(userId);

        Item item = findItemById(itemId);
        newItem.setId(itemId);

        if (!Objects.equals(item.getOwner().getId(), userId))
            throw new BadArgumentException("Только владелец может изменять свою вещь");

        Item updatedItem = repo.save(ItemMapper.toItem(newItem));
        log.info("Изменённая вещь:\n" + updatedItem);
        return ItemMapper.toItemDto(updatedItem);
    }

    @Override
    public List<ItemDto> getItemsByText(String text) {
        log.info("Поиск по тексту: " + text);
        return repo.findByText(text).stream()
                .map(ItemMapper::toItemDto)
                .toList();
    }

    @Override
    public void deleteItem(Long id) {
        repo.deleteById(id);
        log.info("Вещь с id = " + id + " удалена");
    }

    private Item findItemById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Вещи с id = " + id + " нет"));
    }
}
