package com.wanda.epc.entity.energy;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 24小时功率
 * </p>
 *
 * @author chenxin
 * @since 2023/8/14
 */
@Data
public class EnergyPower implements Serializable {

    private Long id;

    private LocalDateTime tm;

    private BigDecimal val;

    private LocalDateTime createTime;

    public EnergyPower() {
    }

    public EnergyPower(LocalDateTime tm, BigDecimal val) {
        this.tm = tm;
        this.val = val;
    }

}