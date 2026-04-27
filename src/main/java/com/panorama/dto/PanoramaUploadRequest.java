package com.panorama.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PanoramaUploadRequest {
    @NotNull(message = "全景图ID不能为空")
    private Integer panoramaImageId;
    
    @NotNull(message = "缩略图ID不能为空")
    private Integer thumbnailImageId;
    
    private String description;
    
    @NotBlank(message = "拍摄时间不能为空")
    private String shootTime;
    
    @NotNull(message = "经度不能为空")
    private Float longitude;
    
    @NotNull(message = "纬度不能为空")
    private Float latitude;
    
    private Integer locationId;
}
