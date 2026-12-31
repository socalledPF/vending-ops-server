package com.ruoyi.vending.service.impl;

import java.util.List;
import jakarta.validation.Validator;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.bean.BeanValidators;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.vending.mapper.InspectorMapper;
import com.ruoyi.vending.domain.Inspector;
import com.ruoyi.vending.service.IInspectorService;
import com.ruoyi.vending.support.RowImporter;

/**
 * 巡检员Service业务层处理
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@Service
public class InspectorServiceImpl implements IInspectorService 
{
    @Autowired
    private InspectorMapper inspectorMapper;

    @Autowired
    private Validator validator;

    /**
     * 查询巡检员
     * 
     * @param inspectorId 巡检员主键
     * @return 巡检员
     */
    @Override
    public Inspector selectInspectorByInspectorId(Long inspectorId)
    {
        return inspectorMapper.selectInspectorByInspectorId(inspectorId);
    }

    /**
     * 查询巡检员列表
     * 
     * @param inspector 巡检员
     * @return 巡检员
     */
    @Override
    public List<Inspector> selectInspectorList(Inspector inspector)
    {
        return inspectorMapper.selectInspectorList(inspector);
    }

    @Override
    public boolean checkInspectorCodeUnique(Inspector inspector)
    {
        Inspector existing = inspectorMapper.selectInspectorByInspectorCode(inspector.getInspectorCode());
        return existing == null || existing.getInspectorId().equals(inspector.getInspectorId());
    }

    @Override
    public String importInspector(List<Inspector> rows, boolean updateSupport, String operName)
    {
        return RowImporter.run(rows, "巡检员", Inspector::getInspectorCode, row -> {
            BeanValidators.validateWithException(validator, row);
            Inspector existing = inspectorMapper.selectInspectorByInspectorCode(row.getInspectorCode());
            if (existing == null)
            {
                row.setCreateBy(operName);
                insertInspector(row);
                return true;
            }
            if (!updateSupport)
            {
                throw new ServiceException("工号已存在");
            }
            row.setInspectorId(existing.getInspectorId());
            row.setUpdateBy(operName);
            updateInspector(row);
            return false;
        });
    }

    /**
     * 新增巡检员
     * 
     * @param inspector 巡检员
     * @return 结果
     */
    @Override
    public int insertInspector(Inspector inspector)
    {
        inspector.setCreateTime(DateUtils.getNowDate());
        return inspectorMapper.insertInspector(inspector);
    }

    /**
     * 修改巡检员
     * 
     * @param inspector 巡检员
     * @return 结果
     */
    @Override
    public int updateInspector(Inspector inspector)
    {
        inspector.setUpdateTime(DateUtils.getNowDate());
        return inspectorMapper.updateInspector(inspector);
    }

    /**
     * 批量删除巡检员
     * 
     * @param inspectorIds 需要删除的巡检员主键
     * @return 结果
     */
    @Override
    public int deleteInspectorByInspectorIds(Long[] inspectorIds)
    {
        return inspectorMapper.deleteInspectorByInspectorIds(inspectorIds);
    }

    /**
     * 删除巡检员信息
     * 
     * @param inspectorId 巡检员主键
     * @return 结果
     */
    @Override
    public int deleteInspectorByInspectorId(Long inspectorId)
    {
        return inspectorMapper.deleteInspectorByInspectorId(inspectorId);
    }
}
