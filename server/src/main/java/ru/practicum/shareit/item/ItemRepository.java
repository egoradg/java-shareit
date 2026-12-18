package ru.practicum.shareit.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByOwnerId(Long id);

    @Query("""
            select it from Item it
            where it.available = true
            and (lower(it.name) like lower(concat('%', :text, '%'))
                   or lower(it.description) like lower(concat('%', :text, '%'))
            )
            """)
    List<Item> findByText(@Param("text") String text);

    List<Item> findAllByRequestIdInAndAvailable(List<Long> requestsIds, boolean b);

    List<Item> findByRequestIdAndAvailable(long requestId, boolean b);
}
