package com.wanda.epc.service.impl;

import cn.hutool.core.date.DateUtil;
import com.wanda.epc.common.constant.SideConstant;
import com.wanda.epc.entity.dto.TwentyFourPowerVoDto;
import com.wanda.epc.entity.request.TwentyFourPowerRequest;
import com.wanda.epc.entity.vo.TwentyFourPowerVo;
import com.wanda.epc.mapper.energy.TwentyFourPowerMapper;
import com.wanda.epc.service.ITwentyFourPowerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * @program: side-collect-service
 * @description: 24小时功率服务实现
 * @author: LianYanFei
 * @create: 2022-08-25 14:25
 **/
@Service
public class TwentyFourPowerServiceImpl implements ITwentyFourPowerService {

    @Resource
    private TwentyFourPowerMapper twentyFourPowerMapper;

    @Value("${epc.buildingId}")
    private String buildingId;

    @Value("${power.tableSuffix}")
    private String tableSuffix;

    @Override
    public List<TwentyFourPowerVo> getTwentyFourPower() {
        String queryTime = DateUtil.format(new Date(), "yyyyMM");
        String queryNowTime = DateUtil.format(DateUtil.beginOfDay(new Date()), "yyyy-MM-dd");
        String tableName = queryTime.concat("_").concat(SideConstant.ENERGY_DATA_TABLE_NAME).concat("_")
                .concat(buildingId).concat("_").concat(tableSuffix);
        TwentyFourPowerVoDto twentyFourPowerVoDto = TwentyFourPowerVoDto.builder().tableName(tableName).nowDate(queryNowTime).build();
        return twentyFourPowerMapper.getTwentyFourPower(twentyFourPowerVoDto);
    }

}