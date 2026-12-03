package com.shop.online_shop.service;

import com.shop.online_shop.dto.OrderItemResponse;
import com.shop.online_shop.dto.OrderResponse;
import com.shop.online_shop.dto.OrderSummaryResponse;
import com.shop.online_shop.entity.*;
import com.shop.online_shop.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

        private final OrderRepository orderRepository;
        private final CartRepository cartRepository;
        private final UserRepository userRepository;
        private final ProductRepository productRepository;
        private final JdbcTemplate jdbcTemplate;
        private final NotificationRepository notificationRepository;

        public OrderService(
                        OrderRepository orderRepository,
                        CartRepository cartRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository,
                        NotificationRepository notificationRepository,
                        JdbcTemplate jdbcTemplate) {

                this.orderRepository = orderRepository;
                this.cartRepository = cartRepository;
                this.userRepository = userRepository;
                this.productRepository = productRepository;
                this.jdbcTemplate = jdbcTemplate;
                this.notificationRepository = notificationRepository;
        }

        /**
         * Đặt hàng từ giỏ hàng hiện tại của người dùng: kiểm tra địa chỉ giao hàng, trạng thái
         * ACTIVE và tồn kho từng sản phẩm, trừ tồn kho, tạo đơn hàng kèm OrderItem, gửi thông
         * báo cho khách hàng lẫn tất cả ADMIN rồi làm trống giỏ hàng.
         */
        @Transactional
        public OrderResponse checkout(Long userId, String shippingAddress) {

                if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
                        throw new RuntimeException("Shipping address cannot be empty!");
                }

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found!"));

                Cart cart = cartRepository.findByUserId(userId)
                                .orElseThrow(() -> new RuntimeException("Cart not found!"));

                if (cart.getItems() == null || cart.getItems().isEmpty()) {
                        throw new RuntimeException("Cart is empty!");
                }

                Order order = new Order();
                order.setUser(user);
                order.setShippingAddress(shippingAddress);
                order.setStatus("PENDING");

                BigDecimal totalAmount = BigDecimal.ZERO;
                List<OrderItemResponse> responseItems = new ArrayList<>();

                for (CartItem cartItem : new ArrayList<>(cart.getItems())) {

                        Product product = productRepository.findById(
                                        cartItem.getProduct().getId())
                                        .orElseThrow(() -> new RuntimeException("Product not found!"));

                        // Không cho phép thanh toán sản phẩm đã bị ẩn
                        if (!"ACTIVE".equals(product.getStatus())) {
                                throw new RuntimeException(
                                                "Sản phẩm " + product.getName()
                                                                + " hiện không còn kinh doanh. Vui lòng xóa khỏi giỏ hàng!");
                        }

                        Integer quantity = cartItem.getQuantity();

                        if (quantity == null || quantity <= 0) {
                                throw new RuntimeException("Invalid product quantity!");
                        }

                        if (product.getQuantity() == null ||
                                        product.getQuantity() < quantity) {
                                throw new RuntimeException(
                                                "Insufficient stock for product: " + product.getName());
                        }

                        BigDecimal subtotal = product.getPrice()
                                        .multiply(BigDecimal.valueOf(quantity));

                        totalAmount = totalAmount.add(subtotal);

                        OrderItem orderItem = new OrderItem();
                        orderItem.setOrder(order);
                        orderItem.setProduct(product);
                        orderItem.setQuantity(quantity);
                        orderItem.setUnitPrice(product.getPrice());

                        order.getItems().add(orderItem);

                        product.setQuantity(product.getQuantity() - quantity);
                        productRepository.save(product);

                        responseItems.add(new OrderItemResponse(
                                        product.getId(),
                                        product.getName(),
                                        quantity,
                                        product.getPrice(),
                                        subtotal));
                }

                order.setTotalAmount(totalAmount);

                Order savedOrder = orderRepository.save(order);

                // Tạo thông báo cho khách hàng
                Notification customerNotification = new Notification();

                customerNotification.setUser(user);
                customerNotification.setOrder(savedOrder);
                customerNotification.setTitle("Đặt hàng thành công");
                customerNotification.setMessage(
                                "Đơn hàng #" + savedOrder.getId()
                                                + " của bạn đã được tạo thành công và đang chờ xác nhận.");
                customerNotification.setRead(false);

                notificationRepository.save(customerNotification);

                // Tạo thông báo cho tất cả Admin
                List<User> admins = userRepository.findAllByRoleIgnoreCase("ADMIN");

                for (User admin : admins) {

                        Notification notification = new Notification();

                        notification.setUser(admin);
                        notification.setOrder(savedOrder);
                        notification.setTitle("Đơn hàng mới");

                        notification.setMessage(
                                        "Khách hàng " + user.getFullName()
                                                        + " vừa đặt đơn hàng #" + savedOrder.getId());

                        notification.setRead(false);

                        notificationRepository.save(notification);
                }

                cart.getItems().clear();
                cartRepository.save(cart);

                return new OrderResponse(
                                savedOrder.getId(),
                                user.getId(),
                                user.getFullName(),
                                savedOrder.getOrderDate(),
                                totalAmount,
                                savedOrder.getStatus(),
                                savedOrder.getShippingAddress(),
                                responseItems);
        }

        /**
         * Lấy lịch sử đơn hàng của một người dùng theo thứ tự mới nhất trước và chuyển sang DTO.
         */
        @Transactional(readOnly = true)
        public List<OrderResponse> getOrderHistory(Long userId) {

                userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found!"));

                List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {

                        List<OrderItemResponse> items = new ArrayList<>();

                        for (OrderItem item : order.getItems()) {

                                items.add(new OrderItemResponse(
                                                item.getProduct().getId(),
                                                item.getProduct().getName(),
                                                item.getQuantity(),
                                                item.getUnitPrice(),
                                                item.getUnitPrice().multiply(
                                                                BigDecimal.valueOf(item.getQuantity()))));
                        }

                        responses.add(new OrderResponse(
                                        order.getId(),
                                        userId,
                                        order.getUser().getFullName(),
                                        order.getOrderDate(),
                                        order.getTotalAmount(),
                                        order.getStatus(),
                                        order.getShippingAddress(),
                                        items));
                }

                return responses;
        }

        /**
         * Tính tổng tiền đơn hàng bằng hàm MySQL thông qua OrderRepository sau khi xác minh
         * đơn hàng thuộc về đúng người dùng.
         */
        @Transactional(readOnly = true)
        public BigDecimal calculateOrderTotal(Long orderId, Long userId) {

                boolean isOwner = orderRepository.existsByIdAndUser_Id(orderId, userId);

                if (!isOwner) {
                        throw new RuntimeException("Order not found!");
                }

                return orderRepository.calculateOrderTotal(orderId);
        }

        /**
         * Gọi stored procedure sp_user_order_summary để thống kê số lượng đơn theo từng trạng thái
         * và tổng chi tiêu đã hoàn thành của người dùng.
         */
        @Transactional(readOnly = true)
        public OrderSummaryResponse getOrderSummary(Long userId) {

                return jdbcTemplate.queryForObject(
                                "CALL sp_user_order_summary(?)",
                                (rs, rowNum) -> new OrderSummaryResponse(
                                                rs.getLong("total_orders"),
                                                rs.getLong("pending_orders"),
                                                rs.getLong("confirmed_orders"),
                                                rs.getLong("shipping_orders"),
                                                rs.getLong("completed_orders"),
                                                rs.getLong("cancelled_orders"),
                                                rs.getBigDecimal("completed_amount")),
                                userId);
        }

        /**
         * Lấy toàn bộ đơn hàng trong hệ thống (mới nhất trước) cho trang quản trị.
         */
        @Transactional(readOnly = true)
        public List<OrderResponse> getAllOrders() {
                List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {
                        responses.add(convertToOrderResponse(order));
                }

                return responses;
        }

        /**
         * Lấy thông tin chi tiết một đơn hàng theo ID cho trang quản trị.
         */
        @Transactional(readOnly = true)
        public OrderResponse getOrderById(Long orderId) {
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new RuntimeException("Order not found!"));

                return convertToOrderResponse(order);
        }

        /**
         * Tìm kiếm đơn hàng theo từ khóa; nếu từ khóa rỗng thì trả về toàn bộ danh sách.
         */
        @Transactional(readOnly = true)
        public List<OrderResponse> searchOrders(String keyword) {
                if (keyword == null || keyword.trim().isEmpty()) {
                        return getAllOrders();
                }

                List<Order> orders = orderRepository.searchOrders(keyword.trim());

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {
                        responses.add(convertToOrderResponse(order));
                }

                return responses;
        }

        /**
         * Lọc danh sách đơn hàng theo trạng thái (không phân biệt hoa thường).
         */
        @Transactional(readOnly = true)
        public List<OrderResponse> getOrdersByStatus(String status) {
                if (status == null || status.trim().isEmpty()) {
                        throw new RuntimeException("Status cannot be empty!");
                }

                List<Order> orders = orderRepository.findByStatusIgnoreCaseOrderByOrderDateDesc(
                                status.trim());

                List<OrderResponse> responses = new ArrayList<>();

                for (Order order : orders) {
                        responses.add(convertToOrderResponse(order));
                }

                return responses;
        }

        /**
         * Cập nhật trạng thái đơn hàng theo quy trình hợp lệ (PENDING -> CONFIRMED/CANCELLED,
         * CONFIRMED -> SHIPPING/CANCELLED, SHIPPING -> COMPLETED); hoàn lại tồn kho nếu hủy
         * và gửi thông báo cho khách hàng.
         */
        @Transactional
        public OrderResponse updateOrderStatus(Long orderId, String newStatus) {

                if (newStatus == null || newStatus.trim().isEmpty()) {
                        throw new RuntimeException("Status cannot be empty!");
                }

                newStatus = newStatus.trim().toUpperCase();

                List<String> validStatuses = List.of(
                                "PENDING",
                                "CONFIRMED",
                                "SHIPPING",
                                "COMPLETED",
                                "CANCELLED");

                if (!validStatuses.contains(newStatus)) {
                        throw new RuntimeException("Invalid order status!");
                }

                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new RuntimeException("Order not found!"));

                String currentStatus = order.getStatus().toUpperCase();

                // Không cho phép cập nhật lại đơn đã hoàn thành hoặc đã hủy
                if (currentStatus.equals("COMPLETED")
                                || currentStatus.equals("CANCELLED")) {
                        throw new RuntimeException(
                                        "Cannot update a completed or cancelled order!");
                }

                // Kiểm tra quy trình chuyển trạng thái
                boolean validTransition = (currentStatus.equals("PENDING")
                                && (newStatus.equals("CONFIRMED")
                                                || newStatus.equals("CANCELLED")))
                                ||
                                (currentStatus.equals("CONFIRMED")
                                                && (newStatus.equals("SHIPPING")
                                                                || newStatus.equals("CANCELLED")))
                                ||
                                (currentStatus.equals("SHIPPING")
                                                && newStatus.equals("COMPLETED"));

                if (!validTransition) {
                        throw new RuntimeException(
                                        "Invalid status transition: "
                                                        + currentStatus + " -> " + newStatus);
                }

                // Nếu hủy đơn, hoàn lại số lượng tồn kho
                if (newStatus.equals("CANCELLED")) {

                        for (OrderItem item : order.getItems()) {

                                Product product = item.getProduct();

                                product.setQuantity(
                                                product.getQuantity() + item.getQuantity());

                                productRepository.save(product);
                        }
                }

                order.setStatus(newStatus);

                Order savedOrder = orderRepository.save(order);

                // Tạo thông báo cho khách hàng
                Notification notification = new Notification();

                notification.setUser(order.getUser());
                notification.setOrder(savedOrder);
                notification.setTitle("Cập nhật trạng thái đơn hàng");
                notification.setMessage(
                                "Đơn hàng #" + savedOrder.getId()
                                                + " của bạn đã được cập nhật trạng thái thành: "
                                                + getStatusDisplayName(newStatus));
                notification.setRead(false);

                notificationRepository.save(notification);

                return convertToOrderResponse(savedOrder);
        }

        /**
         * Ánh xạ thực thể Order và danh sách OrderItem sang DTO OrderResponse.
         */
        private OrderResponse convertToOrderResponse(Order order) {

                List<OrderItemResponse> items = new ArrayList<>();

                for (OrderItem item : order.getItems()) {

                        items.add(new OrderItemResponse(
                                        item.getProduct().getId(),
                                        item.getProduct().getName(),
                                        item.getQuantity(),
                                        item.getUnitPrice(),
                                        item.getUnitPrice().multiply(
                                                        BigDecimal.valueOf(item.getQuantity()))));
                }

                return new OrderResponse(
                                order.getId(),
                                order.getUser().getId(),
                                order.getUser().getFullName(),
                                order.getOrderDate(),
                                order.getTotalAmount(),
                                order.getStatus(),
                                order.getShippingAddress(),
                                items);
        }

        /**
         * Quy đổi mã trạng thái đơn hàng tiếng Anh sang tên hiển thị tiếng Việt.
         */
        private String getStatusDisplayName(String status) {

                return switch (status) {
                        case "PENDING" -> "Chờ xác nhận";
                        case "CONFIRMED" -> "Đã xác nhận";
                        case "SHIPPING" -> "Đang giao hàng";
                        case "COMPLETED" -> "Đã giao thành công";
                        case "CANCELLED" -> "Đã hủy";
                        default -> status;
                };
        }
}
