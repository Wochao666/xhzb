package com.xhzb.nursing.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.nursing.domain.*;
import com.xhzb.nursing.domain.dto.health.CheckInApplyDto;
import com.xhzb.nursing.domain.dto.health.CheckInElderDto;
import com.xhzb.nursing.domain.vo.CheckInDetailVo;
import com.xhzb.nursing.mapper.*;
import com.xhzb.nursing.service.IHealthAssessmentReportService;
import com.xhzb.nursing.service.IHealthAssessmentService;
import com.xhzb.nursing.util.CodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.service.ICheckInService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/**
 * 入住Service业务层处理
 *
 * @author ruoyi
 * @date 2026-07-10
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService {
    @Autowired
    private CheckInMapper checkInMapper;

    @Autowired
    private IHealthAssessmentService healthAssessmentService;

    @Autowired
    private ElderMapper elderMapper;

    @Autowired
    private BedMapper bedMapper;

    @Autowired
    private IHealthAssessmentReportService healthAssessmentReportService;

    /**
     * 查询入住
     *
     * @param id 入住主键
     * @return 入住
     */
    @Override
    public CheckIn selectCheckInById(Long id) {
        return getById(id);
    }

    /**
     * 查询入住列表
     *
     * @param checkIn 入住
     * @return 入住
     */
    @Override
    public List<CheckIn> selectCheckInList(CheckIn checkIn) {
        return checkInMapper.selectCheckInList(checkIn);
    }

    /**
     * 新增入住
     *
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int insertCheckIn(CheckIn checkIn) {
        return save(checkIn) ? 1 : 0;
    }

    /**
     * 修改入住
     *
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int updateCheckIn(CheckIn checkIn) {
        return updateById(checkIn) ? 1 : 0;
    }

    /**
     * 批量删除入住
     *
     * @param ids 需要删除的入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除入住信息
     *
     * @param id 入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInById(Long id) {
        return removeById(id) ? 1 : 0;
    }


    /**
     * 入住申请
     *
     * @param dto
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void apply(CheckInApplyDto dto) {

        // 评估未完成的老人，不能入住
        HealthAssessment healthAssessment = healthAssessmentService.getById(dto.getHealthAssessmentId());
        if (healthAssessment == null || !healthAssessment.getEvaluationProgress().equals(1)) {
            throw new BaseException("评估未完成的老人，不能入住");
        }

        // 校验老人是否已入住
        Elder elder = elderMapper.selectOne(Wrappers.<Elder>lambdaQuery()
                .eq(Elder::getIdCardNo, dto.getCheckInElderDto().getIdCardNo())
                .eq(Elder::getStatus, 1));
        if (elder != null) {
            throw new BaseException("老人已入住");
        }

        //更新床位状态
        Bed bed = bedMapper.selectBedById(dto.getCheckInConfigDto().getBedId());
        // 应该加一个判空
        bed.setBedStatus(1);
        bedMapper.updateById(bed);


        // 新增或更新老人
        elder = saveOrUpdateElder(dto.getCheckInElderDto(), bed);

        // 新增合同
        String contractNo = "HT" + CodeGenerator.generateContractNumber();
        insertContract(contractNo, elder, dto);

        //新增入住
        CheckIn checkIn = insertCheckIn(dto, elder);

        //保存入住配置
        insertCheckInConfig(dto, checkIn);

        //修改入住评估表，并做关联
        healthAssessment.setElderId(elder.getId());
        healthAssessment.setCheckInStatus(1);
        healthAssessmentService.updateById(healthAssessment);

        //入住评估结果表，修改为已入住
        healthAssessmentReportService.update(Wrappers.<HealthAssessmentReport>lambdaUpdate()
                .eq(HealthAssessmentReport::getHealthAssessmentId, healthAssessment.getId())
                .set(HealthAssessmentReport::getCheckInStatus, 1));

    }

    @Autowired
    private CheckInConfigMapper checkInConfigMapper;

    /**
     * 保存入住配置
     *
     * @param dto
     * @param checkIn
     */
    private void insertCheckInConfig(CheckInApplyDto dto, CheckIn checkIn) {
        //属性拷贝
        CheckInConfig checkInConfig = BeanUtil.toBean(dto.getCheckInConfigDto(), CheckInConfig.class);
        checkInConfig.setCheckInId(checkIn.getId());
        checkInConfigMapper.insert(checkInConfig);
    }

    /**
     * 新增入住
     *
     * @param dto
     * @param elder
     * @return
     */
    private CheckIn insertCheckIn(CheckInApplyDto dto, Elder elder) {
        CheckIn checkIn = new CheckIn();
        checkIn.setElderId(elder.getId());
        checkIn.setElderName(elder.getName());
        checkIn.setIdCardNo(elder.getIdCardNo());
        checkIn.setStartDate(dto.getCheckInConfigDto().getStartDate());
        checkIn.setEndDate(dto.getCheckInConfigDto().getEndDate());
        checkIn.setNursingLevelName(dto.getCheckInConfigDto().getNursingLevelName());
        checkIn.setBedNumber(elder.getBedNumber());
        checkIn.setStatus(0);
        checkIn.setRemark(JSONUtil.toJsonStr(dto.getElderFamilyDtoList()));
        save(checkIn);
        return checkIn;

    }

    @Autowired
    private ContractMapper contractMapper;

    /**
     * 新增合同
     *
     * @param contractNo
     * @param elder
     * @param dto
     */
    private void insertContract(String contractNo, Elder elder, CheckInApplyDto dto) {

        // 属性拷贝
        Contract contract = BeanUtil.toBean(dto.getCheckInContractDto(), Contract.class);
        contract.setContractNumber(contractNo);
        contract.setElderId(elder.getId());
        contract.setElderName(elder.getName());
        LocalDateTime startDate = dto.getCheckInConfigDto().getStartDate();
        LocalDateTime endDate = dto.getCheckInConfigDto().getEndDate();
        //设置状态，开始时间如果在当前时间之后，则生效，否则不生效
        Integer status = startDate.isAfter(LocalDateTime.now()) ? 0 : 1;
        contract.setStatus(status);
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);
        contractMapper.insert(contract);

    }

    /**
     * 新增或更新老人
     *
     * @param checkInElderDto
     * @param bed
     * @return
     */
    private Elder saveOrUpdateElder(CheckInElderDto checkInElderDto, Bed bed) {

        // 属性拷贝
        Elder elder = BeanUtil.toBean(checkInElderDto, Elder.class);
        elder.setStatus(1);
        elder.setBedId(bed.getId());
        elder.setBedNumber(bed.getBedNumber());

        // 判断老人之前是否入住过
        Elder elderDb = elderMapper.selectOne(Wrappers.<Elder>lambdaQuery()
                .eq(Elder::getIdCardNo, checkInElderDto.getIdCardNo())
                .eq(Elder::getStatus, 0));
        if (elderDb != null) {
            elder.setId(elderDb.getId());
            //更新
            elderMapper.updateById(elder);

        } else {
            //新增
            elderMapper.insert(elder);
        }

        return elder;
    }

    @Override
    public CheckInDetailVo detail(Long id) {
        return null;
    }
}
