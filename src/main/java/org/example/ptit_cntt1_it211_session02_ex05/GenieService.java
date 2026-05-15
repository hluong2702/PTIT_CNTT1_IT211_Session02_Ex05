package org.example.ptit_cntt1_it211_session02_ex05;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GenieService {

    private static final int MAX_WISHES = 3;
    private static int wishesUsed = 0;
    private static final List<WishHistory> history = new ArrayList<>();
    private static final List<Item> items = new ArrayList<>();
    private static final AtomicLong itemIdGenerator = new AtomicLong(1);

    public synchronized boolean canMakeWish() {
        return wishesUsed < MAX_WISHES;
    }

    public synchronized void useWish() {
        wishesUsed++;
    }

    public void addToHistory(String endpoint, boolean success, String message) {
        history.add(new WishHistory(LocalDateTime.now(), endpoint, success, message));
    }

    public List<WishHistory> getHistory() {
        return new ArrayList<>(history);
    }

    public Item createItem(String name, String description) {
        if (name == null || name.trim().isEmpty() || description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên và mô tả không được để trống");
        }
        Item item = new Item(itemIdGenerator.getAndIncrement(), name, description, "ACTIVE");
        items.add(item);
        return item;
    }

    public Item changeStatus(Long id, String status) {
        if (status == null || (!status.equals("ACTIVE") && !status.equals("INACTIVE"))) {
            throw new IllegalArgumentException("Trạng thái phải là ACTIVE hoặc INACTIVE");
        }
        Item item = items.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("Không tìm thấy item với id: " + id);
        }
        item.setStatus(status);
        return item;
    }

    public String getRandomInfo() {
        List<String> infos = List.of(
            "Thần đèn khuyên bạn nên học hỏi mỗi ngày.",
            "Hôm nay là một ngày tốt để thử điều mới.",
            "Hãy nhớ uống đủ nước và nghỉ ngơi.",
            "Bạn có khả năng đạt được ước mơ của mình.",
            "Thần đèn chúc bạn may mắn!"
        );
        return infos.get((int) (Math.random() * infos.size()));
    }
}
