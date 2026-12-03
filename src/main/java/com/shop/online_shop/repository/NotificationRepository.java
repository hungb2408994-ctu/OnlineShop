package com.shop.online_shop.repository;

import com.shop.online_shop.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    /** Lấy danh sách thông báo của người dùng sắp xếp mới nhất trước. */
    List<Notification> findByUser_IdOrderByCreatedAtDesc(Long userId);

    /** Đếm số thông báo chưa đọc của người dùng. */
    long countByUser_IdAndReadFalse(Long userId);

    /** Tìm thông báo theo ID đồng thời xác minh thuộc về đúng userId. */
    Optional<Notification> findByIdAndUser_Id(
            Long id,
            Long userId
    );
}