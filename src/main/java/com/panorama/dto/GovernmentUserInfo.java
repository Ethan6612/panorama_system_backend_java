package com.panorama.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GovernmentUserInfo {
    private Integer userId;
    private String username;
    private String email;
    private String phone;
    private String department;
    private String position;
    private String role;
    private String token;
}
