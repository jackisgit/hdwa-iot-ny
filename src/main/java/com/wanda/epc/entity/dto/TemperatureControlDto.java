package com.wanda.epc.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program: side-collect-service
 * @description: 温控点位dto
 * @author: LianYanFei
 * @create: 2022-08-26 11:42
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TemperatureControlDto {

    private String tableName;

    private String funcId;

    private String startTime;

    private String sign;

    private List<String> list;

    private String receivetime;

}