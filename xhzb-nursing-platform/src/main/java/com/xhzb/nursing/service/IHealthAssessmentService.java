package com.xhzb.nursing.service;

import java.util.List;

import com.xhzb.nursing.domain.Elder;
import com.xhzb.nursing.domain.HealthAssessment;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xhzb.nursing.domain.HealthAssessmentDataCollection;
import com.xhzb.nursing.domain.dto.health.ElderAssessmentDto;
import com.xhzb.nursing.domain.dto.health.HealthAssessmentDto;

/**
 * 健康评估记录Service接口
 * 
 * @author ruoyi
 * @date 2026-07-10
 */
public interface IHealthAssessmentService extends IService<HealthAssessment>
{
    /**
     * 查询健康评估记录
     * 
     * @param id 健康评估记录主键
     * @return 健康评估记录
     */
    public HealthAssessmentDataCollection selectHealthAssessmentById(Long id);

    /**
     * 查询健康评估记录列表
     * 
     * @param healthAssessment 健康评估记录
     * @return 健康评估记录集合
     */
    public List<HealthAssessment> selectHealthAssessmentList(HealthAssessment healthAssessment);

    /**
     * 新增健康评估记录
     *
     * @param elderAssessmentDto 健康评估记录
     * @return 结果
     */
    public long saveOrUpdateHealthAssessment(ElderAssessmentDto elderAssessmentDto);

    /**
     * 修改健康评估记录
     * 
     * @param elderAssessmentDto 健康评估记录
     * @return 结果
     */
    public long updateHealthAssessment(ElderAssessmentDto elderAssessmentDto);

    /**
     * 批量删除健康评估记录
     * 
     * @param ids 需要删除的健康评估记录主键集合
     * @return 结果
     */
    public int deleteHealthAssessmentByIds(Long[] ids);

    /**
     * 删除健康评估记录信息
     *
     * @param id 健康评估记录主键
     * @return 结果
     */
    public int deleteHealthAssessmentById(Long id);

    /**
     * AI评估流程：保存评估数据 → 第一阶段AI分析（能力评估）→ 第二阶段AI分析（体检报告评估）→ 保存结果
     *
     * @param elderAssessmentDto 老人评估数据
     * @return 评估ID
     */
    public Long processAssessment(ElderAssessmentDto elderAssessmentDto);

    /**
     * 根据健康评估id查询老人信息
     * @param id
     * @return
     */
    Elder getElderById(Long id);
}
