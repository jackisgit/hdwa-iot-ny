package com.wanda.epc.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;

/**
 * @program: side-collect-service
 * @description: 额定值
 * @author: liurs
 * @create: 2022-08-26 11:42
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RatedData {

    private Long id;

    @ApiModelProperty(value = "能耗定额")
    private BigDecimal ratedValue;

    @ApiModelProperty(value = "时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private String time;

}