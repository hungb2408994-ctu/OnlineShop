package com.shop.online_shop.controller;

import com.shop.online_shop.dto.AdminUserResponse;
import com.shop.online_shop.service.AdminUserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * Lấy danh sách toàn bộ người dùng cho bảng quản lý tài khoản.
     */
    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    /**
     * Tìm kiếm người dùng theo từ khóa (đã cắt khoảng trắng) trên tên và email.
     */
    @GetMapping("/search")
    public ResponseEntity<List<AdminUserResponse>> searchUsers(
            @RequestParam String keyword
    ) {
        return ResponseEntity.ok(
                adminUserService.searchUsers(keyword.trim())
        );
    }

    /**
     * Lấy thông tin chi tiết của một người dùng theo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdminUserResponse> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                adminUserService.getUserById(id)
        );
    }

    /**
     * Khóa hoặc mở khóa tài khoản theo cờ "active", truyền email admin hiện tại
     * để ngăn việc tự khóa tài khoản của chính mình.
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request,
            Authentication authentication
    ) {
        Boolean active = request.get("active");

        if (active == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Thiếu trạng thái active"));
        }

        AdminUserResponse response =
                adminUserService.updateUserStatus(
                        id,
                        active,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}