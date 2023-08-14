package com.wanda.epc.entity.energy;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 温度
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
@Data
@TableName(value = "energy_temperature")
public class EnergyTemperature implements Serializable {

    private Long id;

    private String floor;

    private LocalDateTime time;

    private BigDecimal signData;

    private LocalDateTime createTime;

}