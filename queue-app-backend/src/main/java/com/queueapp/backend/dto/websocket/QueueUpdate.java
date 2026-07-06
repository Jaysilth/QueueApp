package com.queueapp.backend.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueueUpdate {

    private String type;
    private String queueNumber;
    private Integer queuePosition;
    private String customerName;
    private String action;
    private String message;
    private Integer remainingTime;
}
