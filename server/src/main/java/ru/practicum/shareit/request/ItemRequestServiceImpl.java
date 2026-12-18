package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.item.ItemService;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.dto.RequestAnswer;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final RequestRepository repo;
    private final ItemRepository itemService;
    private final UserService userService;

    @Override
    public ItemRequestDto getRequestById(long requestId) {
        ItemRequest request = findItemById(requestId);

        List<RequestAnswer> answers = itemService.findByRequestIdAndAvailable(requestId, true)
                .stream()
                .map(RequestAnswer::fromItem)
                .toList();
        System.out.println("-".repeat(20));
        System.out.println(answers);
        System.out.println("-".repeat(20));

        return ItemRequestMapper.toItemRequestDto(request, answers);
    }

    @Override
    public List<ItemRequestDto> getAllRequests() {
        return repo.findAllByOrderByCreatedDesc().stream()
                .map(request -> ItemRequestMapper.toItemRequestDto(request, null))
                .toList();
    }

    @Override
    public List<ItemRequestDto> getUserRequests(Long userId) {
        log.info("Попытка получить запросы пользователя");
        userService.findById(userId);

        List<ItemRequest> usersRequests = repo.findAllByRequestorIdOrderByCreatedDesc(userId);

        List<Long> requestsIds = usersRequests.stream().map(ItemRequest::getId).toList();

        List<Item> items =
                itemService.findAllByRequestIdInAndAvailable(requestsIds, true);
        Map<Long, List<Item>> requestsWithAnswers = items.stream()
                .collect(Collectors.groupingBy(item -> item.getRequest().getId()));

        return usersRequests.stream()
                .map(request -> ItemRequestMapper.toItemRequestDto(
                        request,
                        requestsWithAnswers.getOrDefault(request.getId(), new ArrayList<>()).stream()
                                .map(RequestAnswer::fromItem)
                                .toList()
                ))
                .toList();

    }

    @Override
    public ItemRequestDto create(Long userId, ItemRequestDto itemRequestDto) {
        log.info("Попытка создать запрос");
        User user = UserMapper.toUser(userService.findById(userId));
        ItemRequest request = ItemRequestMapper.toItemRequest(itemRequestDto);
        request.setRequestor(user);
        request.setCreated(LocalDateTime.now());
        ItemRequest createdRequest = repo.save(request);
        log.info("создан запрос: " + createdRequest);
        return ItemRequestMapper.toItemRequestDto(createdRequest, null);
    }

    @Override
    public ItemRequestDto updateRequest(Long requestId, ItemRequestDto newRequest) {
        log.info("Попытка изменить запрос");
        ItemRequest request = findItemById(requestId);

        if (newRequest.getDescription() != null && !newRequest.getDescription().isBlank()) {
            request.setDescription(newRequest.getDescription());
            request.setCreated(LocalDateTime.now());
        }

        ItemRequest updatedRequest = repo.save(request);
        log.info("Изменён запрос: " + updatedRequest);
        return ItemRequestMapper.toItemRequestDto(updatedRequest, null);
    }

    @Override
    public void delete(Long requestId) {
        log.info("Попытка удалить запрос");
        repo.deleteById(requestId);
        log.info("Удалён запрос с id: " + requestId);
    }

    private ItemRequest findItemById(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Вещи с id = " + id + " нет"));
    }
}
