package com.shop.online_shop.repository;

import com.shop.online_shop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Tìm người dùng theo địa chỉ email (dùng cho đăng nhập và xác thực JWT). */
    Optional<User> findByEmail(String email);

    /** Kiểm tra email đã tồn tại trong hệ thống hay chưa. */
    boolean existsByEmail(String email);

    /** Lấy tất cả người dùng có vai trò chỉ định (không phân biệt hoa thường). */
    List<User> findAllByRoleIgnoreCase(String role);

    /** Tìm kiếm người dùng có họ tên hoặc email chứa từ khóa (không phân biệt hoa thường). */
    List<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String fullName,
            String email);

    /** Lấy toàn bộ người dùng sắp xếp theo thời gian tạo mới nhất trước. */
    List<User> findAllByOrderByCreatedAtDesc();
}