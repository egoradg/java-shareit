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
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.RequestItemDto;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.request.ItemRequestMapper;
import ru.practicum.shareit.request.ItemRequestService;
import ru.practicum.shareit.request.RequestRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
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
    private final CommentRepository commentRepository;
    private final BookingRepository bookingRepository;
    private final ItemRequestService requestService;

    @Override
    public ItemDto getItemById(Long id, Long userId) {
        log.debug("попытка найти вещь");
        Item item = findItemById(id);
        log.debug("найдена вещь: " + item);

        List<CommentDto> comments = commentRepository.findAllByItemId(item.getId()).stream()
                .map(CommentMapper::toCommentDto)
                .toList();

        if (userId != null && Objects.equals(item.getOwner().getId(), userId))
            return getItemWithBookingDates(item, comments);
        else
            return ItemMapper.toItemDto(item, null, comments);
    }

    @Override
    @Transactional
    public List<ItemDto> getItemsByUserId(Long userId) {
        userService.findById(userId);

        List<Item> items = repo.findByOwnerId(userId);

        return getItemWithBookingDates(items);
    }

    private List<ItemDto> getItemWithBookingDates(List<Item> items) {
        List<Long> itemsIds = items.stream().map(Item::getId).toList();

        List<Booking> bookings =
                bookingRepository.findAllByItemIdInAndStatusOrderByStartAsc(itemsIds, BookingStatus.APPROVED);

        Map<Long, List<Booking>> bookingsWithDates = bookings.stream()
                .collect(Collectors.groupingBy(b -> b.getItem().getId()));
        return items.stream()
                .map(item -> ItemMapper.toItemDto(item, bookingsWithDates.get(item.getId()), null))
                .toList();
    }

    private ItemDto getItemWithBookingDates(Item item, List<CommentDto> comments) {
        List<Booking> bookings =
                bookingRepository.findAllByItemIdInAndStatusOrderByStartAsc(List.of(item.getId()), BookingStatus.APPROVED);

        System.out.println(comments);
        return ItemMapper.toItemDto(item, bookings, comments);
    }

    @Override
    public ItemDto addItem(RequestItemDto item, Long userId) {
        log.info("Попытка создать вещь");
        User owner = UserMapper.toUser(userService.findById(userId));
        Item itemToCreate = ItemMapper.toItemFromRequest(item);

        if (item.getRequestId() != null) {
            ItemRequest request = ItemRequestMapper.toItemRequest(requestService.getRequestById(item.getRequestId()));
            itemToCreate.setRequest(request);
        }

        itemToCreate.setOwner(owner);

        Item createdItem = repo.save(itemToCreate);

        log.info("Вещь добавлена:\n" + createdItem);
        return ItemMapper.toItemDto(createdItem, null, null);
    }

    @Override
    public ItemDto updateItem(RequestItemDto newItem, Long itemId, Long userId) {
        log.info("Попытка изменить вещь");
        userService.findById(userId);

        Item item = findItemById(itemId);

        if (!Objects.equals(item.getOwner().getId(), userId))
            throw new BadArgumentException("Только владелец может изменять свою вещь");

        String param = newItem.getName();
        if (param != null && !param.isBlank())
            item.setName(param);

        param = newItem.getDescription();
        if (param != null && !param.isBlank())
            item.setDescription(param);

        Boolean boolParam = newItem.getAvailable();
        if (boolParam != null)
            item.setAvailable(boolParam);

        Item updatedItem = repo.save(item);
        log.info("Изменённая вещь:\n" + updatedItem);
        return ItemMapper.toItemDto(updatedItem, null, null);
    }

    @Override
    public List<ItemDto> getItemsByText(String text) {
        log.info("Поиск по тексту: " + text);
        return repo.findByText(text).stream()
                .map(item -> ItemMapper.toItemDto(item, null, null))
                .toList();
    }

    @Override
    public void deleteItem(Long id) {
        log.info("Попытка удалить вещь");
        repo.deleteById(id);
        log.info("Вещь с id = " + id + " удалена");
    }

    private Item findItemById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Вещи с id = " + id + " нет"));
    }

    @Override
    public CommentDto addNewComment(Long userId, Long itemId, CommentDto commentDto) {
        log.info("Попытка оставить отзыв");
        User user = UserMapper.toUser(userService.findById(userId));
        Item item = findItemById(itemId);
        Comment comment = CommentMapper.toComment(commentDto, item, user);
        comment.setCreated(LocalDateTime.now());
        Booking booking = bookingRepository.findByItemIdAndBookerIdAndStatus(itemId, userId, BookingStatus.APPROVED)
                .orElseThrow(() -> new BadArgumentException("Отзыв можно оставлять только если пользовался этой вещью"));
        if (booking.getEnd().isAfter(LocalDateTime.now()))
            throw new BadArgumentException("Отзыв можно оставлять после окончания пользования");
        log.info("бронирование найдено");
        Comment createdComment = commentRepository.save(comment);
        log.info("Оставлен комментарий: " + createdComment);
        return CommentMapper.toCommentDto(createdComment);
    }

    @Override
    public List<Item> findAllByRequestIdInAndAvailableOrderByCreatedDesc(List<Long> requestsIds, boolean b) {
        return repo.findAllByRequestIdInAndAvailable(requestsIds, b);
    }

    @Override
    public List<Item> findByRequestIdAndAvailableOrderByCreatedDesc(long requestId, boolean b) {
        return repo.findByRequestIdAndAvailable(requestId, b);
    }
}
