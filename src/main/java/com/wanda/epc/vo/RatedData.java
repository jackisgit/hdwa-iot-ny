package com.wanda.epc.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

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


    private Double ratedValue;


    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private String time;

}

