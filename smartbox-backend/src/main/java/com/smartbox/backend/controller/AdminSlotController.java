package com.smartbox.backend.controller;

import com.smartbox.backend.model.*;
import com.smartbox.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin/slots")
@CrossOrigin("*")
@RequiredArgsConstructor
public class AdminSlotController {

    private final SlotRepository slotRepository;
    private final LockerRepository lockerRepository;
    private final OrderRepository orderRepository;

    @GetMapping("/{lockerId}")
    public List<Map<String, Object>> getSlotsByLocker(
            @PathVariable String lockerId) {

        Locker locker = lockerRepository.findById(lockerId).orElse(null);
        if (locker == null) return List.of();

        List<Map<String, Object>> result = new ArrayList<>();
        List<String> slotCodes = generateSlotCodes(locker.getTotalSlots());

        List<Order> activeOrders = orderRepository.findByLockerId(lockerId)
                .stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .filter(o -> "ACTIVE".equals(o.getStatus()))
                .toList();

        for (String code : slotCodes) {

            Map<String, Object> slotInfo = new LinkedHashMap<>();
            slotInfo.put("slotCode", code);
            slotInfo.put("lockerId", lockerId);

            Slot savedSlot = slotRepository.findByLockerIdAndSlotCode(lockerId, code);

            if (savedSlot != null && "LOCKED".equals(savedSlot.getStatus())) {
                slotInfo.put("status", "LOCKED");
                slotInfo.put("customerName", null);
                slotInfo.put("expireAt", null);
                slotInfo.put("orderId", null);
                result.add(slotInfo);
                continue;
            }

            Order activeOrder = activeOrders.stream()
                    .filter(o -> o.getSlots() != null && o.getSlots().contains(code))
                    .findFirst()
                    .orElse(null);

            if (activeOrder != null) {
                String expireAt = activeOrder.getExpireAt();
                String status = "RENTED";

                if (expireAt != null) {
                    try {
                        LocalDateTime expire = LocalDateTime.parse(expireAt);
                        LocalDateTime soon = LocalDateTime.now().plusMinutes(30);
                        if (expire.isBefore(soon)) {
                            status = "EXPIRING_SOON";
                        }
                    } catch (Exception ignored) {}
                }

                slotInfo.put("status", status);
                slotInfo.put("customerName", activeOrder.getCustomerName());
                slotInfo.put("expireAt", expireAt);
                slotInfo.put("orderId", activeOrder.getId());
            } else {
                slotInfo.put("status", "AVAILABLE");
                slotInfo.put("customerName", null);
                slotInfo.put("expireAt", null);
                slotInfo.put("orderId", null);
            }

            result.add(slotInfo);
        }

        return result;
    }

    @PostMapping("/{lockerId}/{slotCode}/open")
    public ResponseEntity<String> openSlot(
            @PathVariable String lockerId,
            @PathVariable String slotCode) {

        List<Order> activeOrders = orderRepository.findByLockerId(lockerId)
                .stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .filter(o -> "ACTIVE".equals(o.getStatus()))
                .filter(o -> o.getSlots() != null && o.getSlots().contains(slotCode))
                .toList();

        for (Order order : activeOrders) {
            order.setStatus("COMPLETED");
            orderRepository.save(order);
        }

        Slot slot = slotRepository.findByLockerIdAndSlotCode(lockerId, slotCode);
        if (slot != null) {
            slotRepository.delete(slot);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body("OK");
    }

    @PostMapping("/{lockerId}/{slotCode}/lock")
    public ResponseEntity<String> lockSlot(
            @PathVariable String lockerId,
            @PathVariable String slotCode) {

        Slot slot = slotRepository.findByLockerIdAndSlotCode(lockerId, slotCode);
        if (slot == null) {
            slot = new Slot();
            slot.setId(lockerId + "-" + slotCode);
            slot.setLockerId(lockerId);
            slot.setSlotCode(slotCode);
        }
        slot.setStatus("LOCKED");
        slotRepository.save(slot);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body("OK");
    }

    @PostMapping("/{lockerId}/{slotCode}/activate")
    public ResponseEntity<String> activateSlot(
            @PathVariable String lockerId,
            @PathVariable String slotCode) {

        Slot slot = slotRepository.findByLockerIdAndSlotCode(lockerId, slotCode);
        if (slot != null) {
            slotRepository.delete(slot);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body("OK");
    }

    private List<String> generateSlotCodes(int total) {
        List<String> codes = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D"};
        int perRow = 4;
        int count = 0;
        for (String row : rows) {
            for (int i = 1; i <= perRow && count < total; i++, count++) {
                codes.add(row + i);
            }
        }
        return codes;
    }
}