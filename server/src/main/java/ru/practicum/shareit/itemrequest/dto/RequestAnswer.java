package ru.practicum.shareit.itemrequest.dto;

import lombok.Data;
import ru.practicum.shareit.item.Item;

@Data
public class RequestAnswer {
    private long id;
    private String name;
    private long ownerId;

    public static RequestAnswer fromItem(Item item) {
        RequestAnswer answer = new RequestAnswer();
        answer.setId(item.getId());
        answer.setName(item.getName());
        answer.setOwnerId(item.getOwner().getId());
        return answer;
    }
}
