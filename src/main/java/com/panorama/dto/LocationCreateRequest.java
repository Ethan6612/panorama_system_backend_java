package com.panorama.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class LocationCreateRequest {
    @NotBlank(message = "地点名称不能为空")
    private String name;
    
    @NotNull(message = "经度不能为空")
    private Float longitude;
    
    @NotNull(message = "纬度不能为空")
    private Float latitude;
    
    private Float rating = 0.0f;
    private String category;
    private String description;
    private String address;
    private Integer panoramaId;  // 关联的全景图ID
    private List<Integer> previewImageIds;
}
