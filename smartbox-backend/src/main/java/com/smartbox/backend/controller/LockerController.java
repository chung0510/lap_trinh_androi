package com.smartbox.backend.controller;

import com.smartbox.backend.model.LocationRequest;
import com.smartbox.backend.model.Locker;
import com.smartbox.backend.model.Order;
import com.smartbox.backend.model.Slot;
import com.smartbox.backend.repository.LockerRepository;
import com.smartbox.backend.repository.OrderRepository;
import com.smartbox.backend.repository.SlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
public class LockerController {

    @Autowired
    private LockerRepository lockerRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SlotRepository slotRepository;

    @PostMapping("/generate-lockers")
    public List<Locker> generate(@RequestBody LocationRequest request) {
        // Dùng chung logic với /lockers để availableSlots luôn đúng
        return lockers();
    }

    @GetMapping("/lockers")
    public List<Locker> lockers() {
        List<Locker> lockers = lockerRepository.findAll();

        // Chỉ lấy đơn PAID + ACTIVE
        List<Order> activeOrders = orderRepository.findAll().stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .filter(o -> "ACTIVE".equals(o.getStatus()))
                .toList();

        // Lấy tất cả ngăn bị admin khóa
        List<Slot> lockedSlots = slotRepository.findAll().stream()
                .filter(s -> "LOCKED".equals(s.getStatus()))
                .toList();

        for (Locker locker : lockers) {
            // Đếm ngăn đang thuê
            long usedByOrders = activeOrders.stream()
                    .filter(o -> locker.getLockerId().equals(o.getLockerId()))
                    .mapToLong(o -> o.getSlots() == null ? 0 : o.getSlots().size())
                    .sum();

            // Đếm ngăn bị admin khóa
            long usedByLock = lockedSlots.stream()
                    .filter(s -> locker.getLockerId().equals(s.getLockerId()))
                    .count();

            int available = locker.getTotalSlots() - (int)(usedByOrders + usedByLock);
            locker.setAvailableSlots(Math.max(available, 0));
        }

        return lockers;
    }

    @PutMapping("/api/lockers/{id}/status")
    public ResponseEntity<Locker> updateStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        Locker locker = lockerRepository.findById(id).orElse(null);
        if (locker == null) return ResponseEntity.notFound().build();
        locker.setStatus(body.get("status"));
        return ResponseEntity.ok(lockerRepository.save(locker));
    }

    @PutMapping("/api/lockers/{id}")
    public ResponseEntity<Locker> updateLocker(
            @PathVariable String id,
            @RequestBody Locker body) {
        Locker locker = lockerRepository.findById(id).orElse(null);
        if (locker == null) return ResponseEntity.notFound().build();
        locker.setAddress(body.getAddress());
        return ResponseEntity.ok(lockerRepository.save(locker));
    }

    @PostMapping("/api/lockers")
    public Locker createLocker(@RequestBody Locker locker) {
        return lockerRepository.save(locker);
    }

    @DeleteMapping("/api/lockers/{id}")
    public ResponseEntity<Void> deleteLocker(@PathVariable String id) {
        lockerRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/locker-status/{lockerId}")
    public boolean getLockerStatus(@PathVariable String lockerId) {
        Locker locker = lockerRepository.findById(lockerId).orElse(null);
        if (locker == null) return false;
        return "ACTIVE".equals(locker.getStatus());
    }
}