package com.example.baitaplon.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private double price;

    // Dùng khi upload file ảnh sản phẩm
    private MultipartFile image;

    // Dùng khi trả dữ liệu ra client
    private String imageUrl;
    private String hashValue;  // SHA-256 hash của file (để kiểm tra toàn vẹn)
    private String ownerName;
}
