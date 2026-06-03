// Owner: Admin | Order Management | Admin controller to list and update order statuses
package com.shopping.system.controller;

import com.shopping.system.entity.Order;
import com.shopping.system.entity.OrderStatus;
import com.shopping.system.entity.User;
import com.shopping.system.entity.UserRole;
import com.shopping.system.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public String listOrders(@RequestParam(required = false) String status,
                             Model model, HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        if (user.getRole() != UserRole.ADMIN) return "redirect:/customer/dashboard";

        List<Order> orders = orderService.getAllOrders();
        if (status != null && !status.isBlank()) {
            OrderStatus filterStatus = OrderStatus.valueOf(status);
            orders = orders.stream().filter(o -> o.getStatus() == filterStatus).toList();
        }

        model.addAttribute("orders", orders);
        model.addAttribute("currentUser", user);
        model.addAttribute("allStatuses", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        if (user.getRole() != UserRole.ADMIN) return "redirect:/customer/dashboard";

        try {
            orderService.updateOrderStatus(id, OrderStatus.valueOf(status));
            redirectAttributes.addFlashAttribute("success", "Order status updated to " + status + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
