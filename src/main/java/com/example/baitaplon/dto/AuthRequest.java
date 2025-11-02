package com.example.baitaplon.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class AuthRequest {
    private String username;
    private String password;


}