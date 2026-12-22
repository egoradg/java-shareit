package ru.practicum.shareit.itemrequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestRepository extends JpaRepository<ItemRequest, Long> {
    List<ItemRequest> findAllByRequestorIdOrderByCreatedDesc(Long userId);

    List<ItemRequest> findAllByRequestorIdNotInOrderByCreatedDesc(List<Long> userId);
}
