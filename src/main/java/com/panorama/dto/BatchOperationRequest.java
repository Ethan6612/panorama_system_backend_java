package com.panorama.dto;

import lombok.Data;

import java.util.List;

@Data
public class BatchOperationRequest {
    private List<Integer> dataIds;
    private String action; // delete, publish
}
