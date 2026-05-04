package com.example.kiemtradot2_java_application.service;

import com.example.kiemtradot2_java_application.model.Order;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    public static final List<String> STATUSES = List.of("Chờ xử lý", "Đang giao", "Hoàn thành", "Đã hủy");

    private final List<Order> orders = new ArrayList<>();
    private long nextId = 1;

    public List<Order> findAll() {
        return orders;
    }

    public List<Order> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }

        String lowerKeyword = keyword.trim().toLowerCase();
        List<Order> result = new ArrayList<>();

        for (Order order : orders) {
            if (containsIgnoreCase(order.getOrderCode(), lowerKeyword)
                    || containsIgnoreCase(order.getCustomerName(), lowerKeyword)) {
                result.add(order);
            }
        }

        return result;
    }

    public Order findById(Long id) {
        for (Order order : orders) {
            if (order.getId().equals(id)) {
                return order;
            }
        }

        return null;
    }

    public void create(Order order) {
        order.setId(nextId);
        nextId++;
        orders.add(order);
    }

    public boolean update(Long id, Order order) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(id)) {
                order.setId(id);
                orders.set(i, order);
                return true;
            }
        }

        return false;
    }

    public boolean delete(Long id) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(id)) {
                orders.remove(i);
                return true;
            }
        }

        return false;
    }

    public boolean existsByOrderCode(String orderCode, Long currentId) {
        if (orderCode == null) {
            return false;
        }

        for (Order order : orders) {
            boolean sameId = currentId != null && currentId.equals(order.getId());
            if (!sameId
                    && order.getOrderCode() != null
                    && order.getOrderCode().equalsIgnoreCase(orderCode)) {
                return true;
            }
        }

        return false;
    }

    private boolean containsIgnoreCase(String value, String lowerKeyword) {
        return value != null && value.toLowerCase().contains(lowerKeyword);
    }
}
