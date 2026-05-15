package org.example.ptit_cntt1_it211_session02_ex05;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wish")
public class WishController {

    @Autowired
    private GenieService genieService;

    @PostMapping("/create-item")
    public ResponseEntity<?> createItem(@RequestBody ItemRequest request) {
        if (!genieService.canMakeWish()) {
            genieService.addToHistory("/wish/create-item", false, "Thần đèn đã hết lượt ước!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Thần đèn đã hết lượt ước!"));
        }
        try {
            Item item = genieService.createItem(request.getName(), request.getDescription());
            genieService.useWish();
            genieService.addToHistory("/wish/create-item", true, "Tạo item thành công: " + item.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(item);
        } catch (IllegalArgumentException e) {
            genieService.addToHistory("/wish/create-item", false, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/change-status")
    public ResponseEntity<?> changeStatus(@RequestBody StatusRequest request) {
        if (!genieService.canMakeWish()) {
            genieService.addToHistory("/wish/change-status", false, "Thần đèn đã hết lượt ước!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Thần đèn đã hết lượt ước!"));
        }
        try {
            Item item = genieService.changeStatus(request.getId(), request.getStatus());
            genieService.useWish();
            genieService.addToHistory("/wish/change-status", true, "Thay đổi trạng thái item " + item.getId() + " thành " + item.getStatus());
            return ResponseEntity.ok(item);
        } catch (IllegalArgumentException e) {
            genieService.addToHistory("/wish/change-status", false, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/random-info")
    public ResponseEntity<?> getRandomInfo() {
        if (!genieService.canMakeWish()) {
            genieService.addToHistory("/wish/random-info", false, "Thần đèn đã hết lượt ước!");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Thần đèn đã hết lượt ước!"));
        }
        String info = genieService.getRandomInfo();
        genieService.useWish();
        genieService.addToHistory("/wish/random-info", true, "Nhận thông tin: " + info);
        return ResponseEntity.ok(new InfoResponse(info));
    }

    @GetMapping("/history")
    public ResponseEntity<List<WishHistory>> getHistory() {
        return ResponseEntity.ok(genieService.getHistory());
    }

    // Request classes
    public static class ItemRequest {
        private String name;
        private String description;

        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class StatusRequest {
        private Long id;
        private String status;

        // getters and setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class InfoResponse {
        private String info;

        public InfoResponse(String info) { this.info = info; }
        public String getInfo() { return info; }
        public void setInfo(String info) { this.info = info; }
    }
}
