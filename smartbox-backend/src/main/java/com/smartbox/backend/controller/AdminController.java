package com.smartbox.backend.controller;

import com.smartbox.backend.model.Locker;
import com.smartbox.backend.model.Order;
import com.smartbox.backend.repository.LockerRepository;
import com.smartbox.backend.repository.OrderRepository;
import com.smartbox.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin("*")
@RequiredArgsConstructor
public class AdminController {

    private final OrderRepository orderRepository;
    private final LockerRepository lockerRepository;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {

        List<Order> allOrders = orderRepository.findAll();
        List<Locker> allLockers = lockerRepository.findAll();

        // Tổng số tủ
        int totalLockers = allLockers.size();

        // Tổng số người dùng
        long totalUsers = userRepository.count();

        // Tổng đơn
        int totalOrders = allOrders.size();

        // Tổng doanh thu tất cả thời gian (chỉ đơn PAID)
        long totalRevenue = allOrders.stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .mapToLong(Order::getAmount)
                .sum();

        // Doanh thu hôm nay (theo paidAt)
        LocalDate today = LocalDate.now();
        long todayRevenue = allOrders.stream()
                .filter(o -> "PAID".equals(o.getPaymentStatus()))
                .filter(o -> o.getPaidAt() != null
                        && o.getPaidAt().toLocalDate().equals(today))
                .mapToLong(Order::getAmount)
                .sum();

        // Đơn theo ngày trong tuần hiện tại (chỉ từ T2 đến hôm nay)
        // Key: "T2","T3","T4","T5","T6","T7","CN"
        // Chỉ trả về các ngày <= hôm nay trong tuần này
        DayOfWeek todayDow = today.getDayOfWeek();
        LocalDate monday = today.with(DayOfWeek.MONDAY);

        Map<String, Integer> ordersByDay = new LinkedHashMap<>();
        String[] labels = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
        DayOfWeek[] dows = {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
        };


        for (String label : labels) {
            ordersByDay.put(label, 0);
        }

// Đếm đơn
        for (Order o : allOrders) {
            if (o.getCreatedAt() == null) continue;
            LocalDate orderDate = o.getCreatedAt().toLocalDate();
            if (orderDate.isBefore(monday) || orderDate.isAfter(today)) continue;

            int dayIndex = orderDate.getDayOfWeek().getValue() - 1;
            ordersByDay.merge(labels[dayIndex], 1, Integer::sum);
        }

        // Trạng thái tủ
        List<Map<String, Object>> lockerStatus = new ArrayList<>();
        for (Locker locker : allLockers) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", locker.getLockerId());
            item.put("address", locker.getAddress());
            item.put("status", locker.getStatus());
            item.put("totalSlots", locker.getTotalSlots());
            long usedSlots = allOrders.stream()
                    .filter(o -> locker.getLockerId().equals(o.getLockerId()))
                    .filter(o -> "PAID".equals(o.getPaymentStatus()))
                    .filter(o -> "ACTIVE".equals(o.getStatus()))
                    .mapToLong(o -> o.getSlots() == null ? 0 : o.getSlots().size())
                    .sum();

            int available = locker.getTotalSlots() - (int) usedSlots;
            item.put("availableSlots", Math.max(available, 0));
            item.put("usedSlots", (int) usedSlots);
            lockerStatus.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalLockers", totalLockers);
        result.put("totalUsers", totalUsers);
        result.put("totalOrders", totalOrders);
        result.put("totalRevenue", totalRevenue);
        result.put("todayRevenue", todayRevenue);
        result.put("ordersByDay", ordersByDay);
        result.put("lockers", lockerStatus);

        return result;
    }

    @GetMapping("/orders")
    public List<Map<String, Object>> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Order order : orders) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", order.getId());
            item.put("customerName", order.getCustomerName());
            item.put("lockerId", order.getLockerId());
            item.put("slots", order.getSlots());
            item.put("paymentStatus", order.getPaymentStatus());
            item.put("status", order.getStatus());
            item.put("expireAt", order.getExpireAt());
            item.put("amount", order.getAmount());
            item.put("rentType", order.getRentType());
            result.add(item);
        }

        return result;
    }
}