package com.wanda.epc.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @program: side-collect-service
 * @description: 24小时功率监测响应对象
 * @author: LianYanFei
 * @create: 2022-08-25 14:33
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "24小时功率监测响应对象")
public class TwentyFourPowerVo {

    @ApiModelProperty(value = "功率值")
    private Double powerValue;


    @ApiModelProperty(value = "时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timeFrom;

    @ApiModelProperty(value = "额定能耗")
    private Double ratedValue;


}
