package com.shop.online_shop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    @GetMapping("/cart")
    public String showCartPage() {
        return "user/cart";
    }

    @GetMapping("/checkout")
    public String showCheckoutPage() {
        return "user/checkout";
    }

    @GetMapping("/orders")
    public String showOrderHistory() {
        return "redirect:/my-orders";
    }

    @GetMapping("/my-orders")
    public String showMyOrdersPage() {
        return "my-orders";
    }

    @GetMapping("/notifications")
    public String showNotificationsPage() {
        return "notifications";
    }

    @GetMapping("/admin/products")
    public String showProductsPage() {
        return "admin/products";
    }

    @GetMapping("/admin/categories")
    public String showCategoriesPage() {
        return "admin/categories";
    }

    @GetMapping("/admin/orders")
    public String showOrdersPage() {
        return "admin/orders";
    }

    @GetMapping("/admin/users")
    public String showUsersPage() {
        return "admin/users";
    }
}
