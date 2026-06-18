package com.smartbox.backend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "slots")
public class Slot {

    @Id
    private String id; // VD: "HN001-A1"

    private String lockerId;
    private String slotCode; // VD: "A1", "A2"
    private String status;   // AVAILABLE, RENTED, EXPIRING_SOON, LOCKED
    private String currentOrderId;
    private String customerName;
    private String expireAt;
}