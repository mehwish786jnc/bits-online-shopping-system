// Owner: Mehwish | Admin Dashboard | Aggregates stats for the admin dashboard view
package com.shopping.system.service;

import com.shopping.system.entity.Feedback;
import com.shopping.system.entity.Order;
import com.shopping.system.entity.Product;
import com.shopping.system.repository.FeedbackRepository;
import com.shopping.system.repository.OrderRepository;
import com.shopping.system.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final FeedbackRepository feedbackRepository;

    public DashboardService(ProductRepository productRepository,
                            OrderRepository orderRepository,
                            UserService userService,
                            FeedbackRepository feedbackRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.feedbackRepository = feedbackRepository;
    }

    public long getTotalProducts() {
        return productRepository.count();
    }

    public long getTotalOrders() {
        return orderRepository.count();
    }

    public long getTotalCustomers() {
        return userService.getTotalCustomers();
    }

    // Today's revenue: SUM of non-cancelled orders placed today
    public BigDecimal getTodaySales() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return orderRepository.findTodaysTotalSales(startOfDay, endOfDay);
    }

    // Alias used by AdminController
    public BigDecimal getTodaysSales() {
        return getTodaySales();
    }

    // 5 most recent orders across all customers
    public List<Order> getRecentOrders() {
        return orderRepository.findAll().stream()
                .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                .limit(5)
                .toList();
    }

    // 5 most recent feedback entries
    public List<Feedback> getRecentFeedback() {
        return feedbackRepository.findAllWithAssociations().stream()
                .limit(5)
                .toList();
    }

    // Products with quantityOnHand < 5 — triggers alert badge on admin dashboard
    public List<Product> getLowStockProducts() {
        return productRepository.findByQuantityOnHandLessThan(LOW_STOCK_THRESHOLD);
    }
}
