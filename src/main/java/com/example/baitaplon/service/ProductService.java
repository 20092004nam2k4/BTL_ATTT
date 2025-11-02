package com.example.baitaplon.service;

import com.example.baitaplon.entity.Product;
import com.example.baitaplon.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ✅ Trả về danh sách tất cả sản phẩm
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ✅ Lưu sản phẩm mới (không có file upload)
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
}
