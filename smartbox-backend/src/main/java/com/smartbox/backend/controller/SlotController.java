package com.smartbox.backend.controller;

import com.smartbox.backend.model.Order;
import com.smartbox.backend.model.Slot;
import com.smartbox.backend.repository.OrderRepository;
import com.smartbox.backend.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.smartbox.backend.model.Locker;
import com.smartbox.backend.repository.LockerRepository;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
@RequiredArgsConstructor
public class SlotController {

    private final OrderRepository orderRepository;
    private final SlotRepository slotRepository;
    private final LockerRepository lockerRepository;

    @GetMapping("/available-slots")
    public List<String> getAvailableSlots() {
        List<String> allSlots = Arrays.asList(
                "A1","A2","A3","A4",
                "B1","B2","B3","B4"
        );
        Set<String> blockedSlots = new HashSet<>();

        // Block ngăn đang có order
        for (Order order : orderRepository.findAll()) {
            String ps = order.getPaymentStatus();
            if (!"PAID".equals(ps) && !"PENDING".equals(ps)) continue;
            String st = order.getStatus();
            if ("CANCELLED".equals(st) || "EXPIRED".equals(st) || "COMPLETED".equals(st)) continue;
            if (order.getSlots() != null) {
                blockedSlots.addAll(order.getSlots());
            }
        }

        // Block ngăn bị admin khóa thủ công
        for (Slot slot : slotRepository.findAll()) {
            if ("LOCKED".equals(slot.getStatus())) {
                blockedSlots.add(slot.getSlotCode());
            }
        }

        List<String> available = new ArrayList<>();
        for (String slot : allSlots) {
            if (!blockedSlots.contains(slot)) {
                available.add(slot);
            }
        }
        return available;
    }

    @GetMapping("/available-slots-app/{lockerId}")
    public List<String> getAvailableSlots(@PathVariable String lockerId) {
        List<String> allSlots = Arrays.asList(
                "A1","A2","A3","A4",
                "B1","B2","B3","B4"
        );
        Set<String> blockedSlots = new HashSet<>();

        Locker locker = lockerRepository.findById(lockerId).orElse(null);
        if (locker == null || !"ACTIVE".equals(locker.getStatus())) {
            return new ArrayList<>();
        }

        // Block ngăn đang có order
        for (Order order : orderRepository.findAll()) {
            if (!lockerId.equals(order.getLockerId())) continue;
            String ps = order.getPaymentStatus();
            if (!"PAID".equals(ps) && !"PENDING".equals(ps)) continue;
            String st = order.getStatus();
            if ("CANCELLED".equals(st) || "EXPIRED".equals(st) || "COMPLETED".equals(st)) continue;
            if (order.getSlots() != null) {
                blockedSlots.addAll(order.getSlots());
            }
        }

        // Block ngăn bị admin khóa thủ công — lọc theo lockerId
        for (Slot slot : slotRepository.findByLockerId(lockerId)) {
            if ("LOCKED".equals(slot.getStatus())) {
                blockedSlots.add(slot.getSlotCode());
            }
        }

        List<String> result = new ArrayList<>();
        for (String slot : allSlots) {
            if (!blockedSlots.contains(slot)) {
                result.add(slot);
            }
        }
        return result;
    }

    @GetMapping("/active-slots")
    public List<String> getActiveSlots() {
        Set<String> active = new HashSet<>();
        for (Order order : orderRepository.findAll()) {
            if (!"PAID".equals(order.getPaymentStatus())) continue;
            if (order.getSlots() != null) {
                active.addAll(order.getSlots());
            }
        }
        return new ArrayList<>(active);
    }
}