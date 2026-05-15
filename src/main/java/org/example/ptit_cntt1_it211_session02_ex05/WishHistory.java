package org.example.ptit_cntt1_it211_session02_ex05;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WishHistory {
    private LocalDateTime timestamp;
    private String endpoint;
    private boolean success;
    private String message;
}
