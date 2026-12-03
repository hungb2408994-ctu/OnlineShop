package com.shop.online_shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    /** Hiển thị trang đăng nhập người dùng. */
    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    /** Hiển thị trang đăng ký tài khoản người dùng. */
    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    /** Hiển thị trang giỏ hàng. */
    @GetMapping("/cart")
    public String showCartPage() {
        return "user/cart";
    }

    /** Hiển thị trang thanh toán đơn hàng. */
    @GetMapping("/checkout")
    public String showCheckoutPage() {
        return "user/checkout";
    }

    /** Chuyển hướng đường dẫn /orders cũ sang trang lịch sử đơn hàng /my-orders. */
    @GetMapping("/orders")
    public String showOrderHistory() {
        return "redirect:/my-orders";
    }

    /** Hiển thị trang lịch sử đơn hàng của người dùng. */
    @GetMapping("/my-orders")
    public String showMyOrdersPage() {
        return "my-orders";
    }

    /** Hiển thị trang danh sách thông báo của người dùng. */
    @GetMapping("/notifications")
    public String showNotificationsPage() {
        return "notifications";
    }

    /** Hiển thị trang quản lý sản phẩm (Admin). */
    @GetMapping("/admin/products")
    public String showProductsPage() {
        return "admin/products";
    }

    /** Hiển thị trang quản lý danh mục (Admin). */
    @GetMapping("/admin/categories")
    public String showCategoriesPage() {
        return "admin/categories";
    }

    /** Hiển thị trang quản lý đơn hàng (Admin). */
    @GetMapping("/admin/orders")
    public String showOrdersPage() {
        return "admin/orders";
    }

    /** Hiển thị trang quản lý người dùng (Admin). */
    @GetMapping("/admin/users")
    public String showUsersPage() {
        return "admin/users";
    }
}
