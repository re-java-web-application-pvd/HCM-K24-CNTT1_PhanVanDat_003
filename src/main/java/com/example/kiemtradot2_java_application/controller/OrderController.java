package com.example.kiemtradot2_java_application.controller;

import com.example.kiemtradot2_java_application.model.Order;
import com.example.kiemtradot2_java_application.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String list(@RequestParam(name = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("orders", orderService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "orders/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("order", new Order());
        addFormData(model, "Thêm đơn hàng");
        return "orders/form";
    }

    @PostMapping
    public String create(@ModelAttribute("order") Order order,
                         BindingResult result,
                         Model model) {
        validateOrder(order, result, null);
        if (result.hasErrors()) {
            addFormData(model, "Thêm đơn hàng");
            return "orders/form";
        }

        orderService.create(order);
        return "redirect:/orders";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Order order = orderService.findById(id);
        if (order == null) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        addFormData(model, "Cập nhật đơn hàng");
        return "orders/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
                         @ModelAttribute("order") Order order,
                         BindingResult result,
                         Model model) {
        validateOrder(order, result, id);
        if (result.hasErrors()) {
            order.setId(id);
            addFormData(model, "Cập nhật đơn hàng");
            return "orders/form";
        }

        orderService.update(id, order);
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        orderService.delete(id);
        return "redirect:/orders";
    }

    private void addFormData(Model model, String title) {
        model.addAttribute("title", title);
        model.addAttribute("statuses", OrderService.STATUSES);
    }

        private void validateOrder(Order order, BindingResult result, Long currentId) {
        normalize(order);

        if (isBlank(order.getOrderCode())) {
            result.rejectValue("orderCode", "orderCode.required", "Mã đơn hàng là bắt buộc.");
        } else if (order.getOrderCode().length() < 6 || order.getOrderCode().length() > 20) {
            result.rejectValue("orderCode", "orderCode.size", "Mã đơn hàng phải từ 6 đến 20 ký tự.");
        } else if (!order.getOrderCode().matches("[A-Za-z0-9]+")) {
            result.rejectValue("orderCode", "orderCode.pattern", "Mã đơn hàng chỉ gồm chữ và số.");
        } else if (orderService.existsByOrderCode(order.getOrderCode(), currentId)) {
            result.rejectValue("orderCode", "orderCode.duplicate", "Mã đơn hàng đã tồn tại.");
        }

        if (isBlank(order.getCustomerName())) {
            result.rejectValue("customerName", "customerName.required", "Tên khách hàng là bắt buộc.");
        } else if (order.getCustomerName().length() < 5 || order.getCustomerName().length() > 100) {
            result.rejectValue("customerName", "customerName.size", "Tên khách hàng phải từ 5 đến 100 ký tự.");
        }

        if (order.getOrderDate() == null) {
            result.rejectValue("orderDate", "orderDate.required", "Ngày đặt là bắt buộc.");
        } else if (order.getOrderDate().isAfter(LocalDate.now())) {
            result.rejectValue("orderDate", "orderDate.future", "Ngày đặt không được lớn hơn ngày hiện tại.");
        }

        if (order.getTotalAmount() == null) {
            result.rejectValue("totalAmount", "totalAmount.required", "Tổng tiền là bắt buộc.");
        } else if (order.getTotalAmount() <= 0) {
            result.rejectValue("totalAmount", "totalAmount.positive", "Tổng tiền phải lớn hơn 0.");
        } else if (order.getTotalAmount() > 1_000_000_000) {
            result.rejectValue("totalAmount", "totalAmount.max", "Tổng tiền không được vượt quá 1.000.000.000 VNĐ.");
        }

        if (isBlank(order.getStatus())) {
            result.rejectValue("status", "status.required", "Trạng thái là bắt buộc.");
        } else if (!OrderService.STATUSES.contains(order.getStatus())) {
            result.rejectValue("status", "status.invalid", "Trạng thái không hợp lệ.");
        }

        if (order.getNote() != null && order.getNote().length() > 300) {
            result.rejectValue("note", "note.max", "Ghi chú tối đa 300 ký tự.");
        }
    }

    private void normalize(Order order) {
        order.setOrderCode(trim(order.getOrderCode()));
        order.setCustomerName(trim(order.getCustomerName()));
        order.setStatus(trim(order.getStatus()));
        order.setNote(trim(order.getNote()));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
