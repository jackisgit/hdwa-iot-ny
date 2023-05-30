package com.wanda.epc.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @program: side-collect-service
 * @description: 能源统计响应对象
 * @author: LianYanFei
 * @create: 2022-08-25 14:33
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "24小时功率监测响应对象")
public class EnergyStatisticalVo {

    @ApiModelProperty(value = "天能耗使用率")
    private BigDecimal dayUsage;

    @ApiModelProperty(value = "周能耗使用率")
    private BigDecimal weekUsage;

    @ApiModelProperty(value = "月能耗使用率")
    private BigDecimal monthUsage;

    @ApiModelProperty(value = "年能耗使用率")
    private BigDecimal yearUsage;

    @ApiModelProperty(value = "实际使用能耗")
    private List<TwentyFourPowerVo> actualUsageList;

    @ApiModelProperty(value = "天能耗数量")
    private Double day;

    @ApiModelProperty(value = "周能耗数量")
    private Double week;

    @ApiModelProperty(value = "月能耗数量")
    private Double month;

    @ApiModelProperty(value = "年能耗数量")
    private Double year;

    @ApiModelProperty(value = "天能耗定额")
    private Double dayQuota;

    @ApiModelProperty(value = "周能耗定额")
    private Double weekQuota;

    @ApiModelProperty(value = "月能耗定额")
    private Double monthQuota;

    @ApiModelProperty(value = "年能耗定额")
    private Double yearQuota;

    @ApiModelProperty(value = "去年能耗数量")
    private Double lastYear;



}
