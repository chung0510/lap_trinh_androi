package com.smartbox.backend.service;

import com.smartbox.backend.model.Locker;
import com.smartbox.backend.model.Order;
import com.smartbox.backend.repository.LockerRepository;
import com.smartbox.backend.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PendingOrderCleanupService {

    private final OrderRepository orderRepository;
    private final LockerRepository lockerRepository;
    @Scheduled(fixedDelay = 30000)
    public void cancelExpiredPendingOrders() {

        List<Order> pendingOrders = orderRepository.findAll()
                .stream()
                .filter(o -> "PENDING".equals(o.getPaymentStatus()))
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .toList();

        LocalDateTime now = LocalDateTime.now();

        for (Order order : pendingOrders) {
            if (order.getCreatedAt() == null) continue;

            if (order.getCreatedAt().plusMinutes(1).isBefore(now)) {
                order.setStatus("CANCELLED");
                orderRepository.save(order);
            }
        }
    }
}