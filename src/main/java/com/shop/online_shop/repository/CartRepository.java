
package com.shop.online_shop.repository;

import com.shop.online_shop.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    /** Tìm giỏ hàng gắn với userId tương ứng. */
    Optional<Cart> findByUserId(Long userId);
}
