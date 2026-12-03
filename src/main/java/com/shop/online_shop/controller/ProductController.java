
package com.shop.online_shop.controller;

import com.shop.online_shop.entity.Product;
import com.shop.online_shop.service.ProductService;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm cho API quản trị.
     */
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    /**
     * Lấy thông tin chi tiết một sản phẩm theo ID.
     */
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    /**
     * Tìm kiếm sản phẩm theo từ khóa qua ProductService.
     */
    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String keyword) {

        return productService.searchProducts(keyword);
    }

    /**
     * Lọc sản phẩm trong khoảng giá [minPrice, maxPrice].
     */
    @GetMapping("/filter")
    public List<Product> filterProducts(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {

        return productService.filterProducts(minPrice, maxPrice);
    }

    /**
     * Thêm mới sản phẩm vào hệ thống.
     */
    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    /**
     * Cập nhật thông tin sản phẩm theo ID.
     */
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {

        return productService.updateProduct(id, product);
    }

    /**
     * Xóa (hoặc ẩn) sản phẩm theo ID và trả về thông báo xác nhận.
     */
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "Xóa sản phẩm thành công";
    }
}
