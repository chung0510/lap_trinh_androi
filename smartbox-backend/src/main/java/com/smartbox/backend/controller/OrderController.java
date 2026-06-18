package com.smartbox.backend.controller;

import com.smartbox.backend.model.*;
import com.smartbox.backend.repository.ExtendOrderRepository;
import com.smartbox.backend.repository.LockerRepository;
import com.smartbox.backend.repository.OrderRepository;
import com.smartbox.backend.service.PriceUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final LockerRepository lockerRepository;
    private final ExtendOrderRepository extendOrderRepository;

    @PostMapping("/create-order")
    public Order createOrder(@RequestBody Order order) {
        order.setPaymentCode(generatePaymentCode());
        order.setLockerCode(generateLockerCode());
        order.setCreatedAt(LocalDateTime.now());
        order.setPaymentStatus("PENDING");

        if (order.getLockerId() != null) {
            order.setStatus("ACTIVE");
            if (order.getCodeUsedCount() == null) {
                order.setCodeUsedCount(0);
            }
            if (order.getDuration() != null && order.getRentType() != null) {
                LocalDateTime expireAt =
                        calculateExpireAt(
                                normalizeRentType(order.getRentType()),
                                order.getDuration()
                        );
                order.setExpireAt(expireAt.toString());

                if ("ONE_TIME".equals(normalizeRentType(order.getRentType()))) {
                    Map<String, Integer> slotUses = new HashMap<>();
                    for (String slot : order.getSlots()) {
                        slotUses.put(slot, 2);
                    }
                    order.setSlotUses(slotUses);
                }

                if (order.getAmount() <= 0) {
                    order.setAmount(
                            calculateAmount(
                                    order.getSlots().size(),
                                    normalizeRentType(order.getRentType()),
                                    order.getDuration()
                            )
                    );
                }
            }
        }
        return orderRepository.save(order);
    }

    private long calculateAmount(int quantity, String rentType, int duration) {
        return (long) quantity * duration * PriceUtils.getUnitPrice(rentType);
    }

    @PostMapping("/create-order-smb")
    public Order createOrderSmartBox(@RequestBody Order order) {

        order.setCreatedAt(LocalDateTime.now());
        order.setPaymentCode(generatePaymentCode());
        order.setLockerCode(generateLockerCode());
        order.setPaymentStatus("PENDING");
        order.setStatus("ACTIVE");

        if (order.getSlots() != null
                && !order.getSlots().isEmpty()
                && order.getDuration() != null
                && order.getRentType() != null) {

            String rentType = normalizeRentType(order.getRentType());

            order.setAmount(calculateAmount(order.getSlots().size(), rentType, order.getDuration()));

            if (!"ONE_TIME".equals(rentType)) {
                LocalDateTime expireAt = calculateExpireAt(rentType, order.getDuration());
                order.setExpireAt(expireAt.toString());
            }

            if ("ONE_TIME".equals(rentType)) {
                Map<String, Integer> slotUses = new HashMap<>();
                for (String slot : order.getSlots()) {
                    slotUses.put(slot, 2);
                }
                order.setSlotUses(slotUses);
            }
        }

        return orderRepository.save(order);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order-by-locker-code/{lockerCode}")
    public ResponseEntity<Order> getOrderByLockerCode(
            @PathVariable String lockerCode,
            @RequestParam(required = false) String lockerId) {

        Order order;

        if (lockerId != null && !lockerId.trim().isEmpty()) {
            order = orderRepository.findByLockerCodeAndLockerId(lockerCode, lockerId);
        } else {
            order = orderRepository.findByLockerCode(lockerCode);
        }

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        String status = order.getStatus();
        if ("CANCELLED".equals(status)
                || "COMPLETED".equals(status)
                || "EXPIRED".equals(status)) {
            return ResponseEntity.notFound().build();
        }

        if (!"PAID".equals(order.getPaymentStatus())) {
            return ResponseEntity.notFound().build();
        }

        if (order.getExpireAt() != null) {
            try {
                LocalDateTime expireTime = LocalDateTime.parse(order.getExpireAt());
                if (LocalDateTime.now().isAfter(expireTime)) {
                    order.setStatus("EXPIRED");
                    orderRepository.save(order);
                    return ResponseEntity.notFound().build();
                }
            } catch (Exception ignored) {}
        }

        return ResponseEntity.ok(order);
    }

    private String normalizeRentType(String rentType) {
        if (!hasText(rentType)) {
            return rentType;
        }
        if ("ONCE".equalsIgnoreCase(rentType)) {
            return "ONE_TIME";
        }
        return rentType.toUpperCase(Locale.ROOT);
    }

    private String generatePaymentCode() {
        Random random = new Random();
        int number = 10000 + random.nextInt(90000);
        return "SMB" + number + "VNS";
    }

    private String generateLockerCode() {
        Random random = new Random();
        int number = 1000 + random.nextInt(9000);
        return String.valueOf(number);
    }

    @PostMapping("/check-locker")
    public boolean checkLocker(@RequestBody Order request) {

        Order order = orderRepository.findByLockerCode(request.getLockerCode());
        if (order == null) return false;
        if (order.isReturned()) return false;
        if ("COMPLETED".equals(order.getStatus())) return false;
        if ("EXPIRED".equals(order.getStatus())) return false;

        if (request.getLockerId() != null && !request.getLockerId().trim().isEmpty()) {
            if (!request.getLockerId().equals(order.getLockerId())) {
                return false;
            }
        }

        if (order.getSlots() == null
                || !order.getSlots().contains(request.getSelectedSlot())) {
            return false;
        }

        String rentType = normalizeRentType(
                order.getRentType() != null ? order.getRentType() : order.getDurationType()
        );

        if ("ONE_TIME".equals(rentType)) {

            String slot = request.getSelectedSlot();
            Integer remain = order.getSlotUses() == null
                    ? null
                    : order.getSlotUses().get(slot);

            if (remain == null || remain <= 0) return false;
            order.getSlotUses().put(slot, remain - 1);

            boolean allUsed = order.getSlotUses().values()
                    .stream()
                    .allMatch(v -> v <= 0);

            if (allUsed) {
                order.setStatus("COMPLETED");
            }

            orderRepository.save(order);
            return true;

        } else {

            if (order.getExpireAt() != null) {
                try {
                    LocalDateTime expireTime = LocalDateTime.parse(order.getExpireAt());
                    if (LocalDateTime.now().isAfter(expireTime)) {
                        order.setStatus("EXPIRED");
                        orderRepository.save(order);
                        return false;
                    }
                } catch (Exception ignored) {}
            }

            return true;
        }
    }

    // Không dùng nữa — LockerController tính real-time từ orders
    private void releaseLocker(Order order) {
    }

    @GetMapping("/check-payment/{paymentCode}")
    public PaymentStatusResponse checkPayment(@PathVariable String paymentCode) {
        Order order = orderRepository.findByPaymentCode(paymentCode);
        if (order != null) {
            return new PaymentStatusResponse(order.getPaymentStatus());
        }

        ExtendOrder extendOrder = extendOrderRepository.findByPaymentCode(paymentCode);
        if (extendOrder != null) {
            return new PaymentStatusResponse(extendOrder.getPaymentStatus());
        }

        return new PaymentStatusResponse("NOT_FOUND");
    }

    @PostMapping("/fake-payment/{paymentCode}")
    public String fakePayment(@PathVariable String paymentCode) {
        Order order = orderRepository.findByPaymentCode(paymentCode);
        if (order != null) {
            markOrderPaid(order);
            return "{\"status\":\"SUCCESS\"}";
        }

        ExtendOrder extendOrder = extendOrderRepository.findByPaymentCode(paymentCode);
        if (extendOrder != null) {
            markExtendPaid(extendOrder);
            return "{\"status\":\"SUCCESS\"}";
        }

        return "{\"status\":\"NOT_FOUND\"}";
    }

    @PostMapping({"/webhook/payment", "/sepay-webhook"})
    public ResponseEntity<?> paymentWebhook(@RequestBody Object body) {
        try {
            processWebhookText(String.valueOf(body));
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("ERROR");
        }
    }

    @GetMapping("/orders/{userId}")
    public List<Order> getUserOrders(@PathVariable String userId) {
        return orderRepository.findByUserId(userId);
    }

    @GetMapping("/rented-lockers/{userId}")
    public List<Order> getRentedLockers(@PathVariable String userId) {
        return orderRepository.findByUserId(userId).stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .toList();
    }

    @GetMapping("/free-slots/{lockerId}")
    public List<Integer> getFreeSlots(@PathVariable String lockerId) {
        Locker locker = lockerRepository.findById(lockerId).orElse(null);
        if (locker == null) {
            return List.of();
        }

        List<Order> orders = orderRepository.findByLockerId(lockerId);
        Set<Integer> usedSlots = new HashSet<>();
        for (Order order : orders) {
            if ("PAID".equals(order.getPaymentStatus())
                    && "ACTIVE".equals(order.getStatus())
                    && order.getSlotNumber() != null) {
                usedSlots.add(order.getSlotNumber());
            }
        }

        List<Integer> freeSlots = new ArrayList<>();
        for (int i = 1; i <= locker.getTotalSlots(); i++) {
            if (!usedSlots.contains(i)) {
                freeSlots.add(i);
            }
        }
        return freeSlots;
    }

    @PostMapping("/create-extend/{id}")
    public ExtendOrder createExtendOrder(@PathVariable String id, @RequestBody ExtendRequest request) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return null;

        ExtendOrder extend = new ExtendOrder();
        extend.setOrderId(id);
        extend.setDuration(request.getDuration());
        extend.setRentType(normalizeRentType(request.getRentType()));
        extend.setPaymentCode(generatePaymentCode());
        extend.setPaymentStatus("PENDING");

        int slotCount = order.getSlots() == null ? 1 : order.getSlots().size();
        extend.setAmount(
                (int)(slotCount * PriceUtils.getUnitPrice(extend.getRentType()) * extend.getDuration())
        );
        return extendOrderRepository.save(extend);
    }

    @PostMapping("/finish-order/{orderId}")
    public Order finishOrder(@PathVariable String orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) throw new RuntimeException("Order not found");
        if ("COMPLETED".equals(order.getStatus())) return order;

        // Không cập nhật availableSlots nữa — LockerController tính real-time
        order.setStatus("COMPLETED");
        return orderRepository.save(order);
    }

    @PostMapping("/cancel-order/{id}")
    public Order cancelOrder(@PathVariable String id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) return null;

        order.setStatus("CANCELLED");
        order.setCodeUsedCount(0);
        return orderRepository.save(order);
    }

    private void processWebhookText(String rawData) {
        List<Order> orders = orderRepository.findAll();
        for (Order order : orders) {
            if (order.getPaymentCode() != null && rawData.contains(order.getPaymentCode())) {
                markOrderPaid(order);
                break;
            }
        }

        List<ExtendOrder> extendOrders = extendOrderRepository.findAll();
        for (ExtendOrder extend : extendOrders) {
            if (extend.getPaymentCode() != null && rawData.contains(extend.getPaymentCode())) {
                markExtendPaid(extend);
                break;
            }
        }
    }

    private void markOrderPaid(Order order) {
        if ("PAID".equals(order.getPaymentStatus())) return;

        order.setPaymentStatus("PAID");
        order.setPaidAt(LocalDateTime.now());
        if (order.getStatus() == null) {
            order.setStatus("ACTIVE");
        }
        orderRepository.save(order);

        // Không cập nhật availableSlots nữa — LockerController tính real-time
    }

    private void markExtendPaid(ExtendOrder extend) {
        if ("PAID".equals(extend.getPaymentStatus())) return;

        extend.setPaymentStatus("PAID");
        extendOrderRepository.save(extend);

        Order order = orderRepository.findById(extend.getOrderId()).orElse(null);
        if (order == null || order.getExpireAt() == null) return;

        LocalDateTime expireTime = LocalDateTime.parse(order.getExpireAt());
        switch (extend.getRentType()) {
            case "HOUR" -> expireTime = expireTime.plusHours(extend.getDuration());
            case "DAY" -> expireTime = expireTime.plusDays(extend.getDuration());
            case "MONTH" -> expireTime = expireTime.plusMonths(extend.getDuration());
            case "ONE_TIME" -> expireTime = LocalDateTime.now().plusHours(1);
        }
        order.setExpireAt(expireTime.toString());
        orderRepository.save(order);
    }

    private LocalDateTime calculateExpireAt(String rentType, int duration) {
        return switch (rentType) {
            case "HOUR" -> LocalDateTime.now().plusHours(duration);
            case "DAY" -> LocalDateTime.now().plusDays(duration);
            case "MONTH" -> LocalDateTime.now().plusMonths(duration);
            case "ONE_TIME" -> LocalDateTime.now().plusHours(1);
            default -> LocalDateTime.now().plusHours(duration);
        };
    }

    public static class ExtendRequest {
        private int duration;
        private String rentType;

        public int getDuration() { return duration; }
        public void setDuration(int duration) { this.duration = duration; }
        public String getRentType() { return rentType; }
        public void setRentType(String rentType) { this.rentType = rentType; }
    }
}