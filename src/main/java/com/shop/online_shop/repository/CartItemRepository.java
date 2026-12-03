
package com.shop.online_shop.repository;

import com.shop.online_shop.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /** Tìm một mục trong giỏ hàng theo cartId và productId. */
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
}
