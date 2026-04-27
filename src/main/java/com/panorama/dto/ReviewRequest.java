package com.panorama.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotBlank(message = "操作类型不能为空")
    private String action; // approve, reject
    
    private String comment;
}
