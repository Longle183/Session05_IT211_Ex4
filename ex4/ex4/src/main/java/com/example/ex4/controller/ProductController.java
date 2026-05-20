package com.example.ex4.controller;

import com.example.ex4.entity.Product;
import com.example.ex4.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.ok(productRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(product -> ResponseEntity.ok(product))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Tên sản phẩm không được để trống");
        }

        if (product.getPrice() <= 0) {
            return ResponseEntity.badRequest().body("Giá sản phẩm phải lớn hơn 0");
        }

        product.setId(null);
        Product savedProduct = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    // PUT: cập nhật toàn bộ sản phẩm
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFullProduct(
            @PathVariable Long id,
            @RequestBody Product productRequest
    ) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy sản phẩm có ID = " + id);
        }

        if (productRequest.getName() == null || productRequest.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("PUT phải gửi đầy đủ name");
        }

        if (productRequest.getPrice() <= 0) {
            return ResponseEntity.badRequest().body("PUT phải gửi price > 0");
        }

        productRequest.setId(id);

        Product updatedProduct = productRepository.save(productRequest);

        return ResponseEntity.ok(updatedProduct);
    }

    // PATCH: cập nhật một phần sản phẩm
    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartialProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {
        Product product = productRepository.findById(id).orElse(null);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy sản phẩm có ID = " + id);
        }

        if (updates.containsKey("name")) {
            String name = updates.get("name").toString();

            if (name.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Tên sản phẩm không được để trống");
            }

            product.setName(name);
        }

        if (updates.containsKey("price")) {
            double price = Double.parseDouble(updates.get("price").toString());

            if (price <= 0) {
                return ResponseEntity.badRequest().body("Giá sản phẩm phải lớn hơn 0");
            }

            product.setPrice(price);
        }

        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }

    // DELETE: xóa sản phẩm
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Không tìm thấy sản phẩm có ID = " + id);
        }

        productRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}