package com.wanda.epc.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class PointValueQuery {
    private List<String> points;
    private String projectId;
}
