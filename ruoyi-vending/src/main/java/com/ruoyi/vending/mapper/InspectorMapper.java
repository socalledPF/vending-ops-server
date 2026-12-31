package com.ruoyi.vending.mapper;

import java.util.List;
import com.ruoyi.vending.domain.Inspector;

/**
 * 巡检员Mapper接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface InspectorMapper 
{
    /**
     * 查询巡检员
     * 
     * @param inspectorId 巡检员主键
     * @return 巡检员
     */
    public Inspector selectInspectorByInspectorId(Long inspectorId);

    /**
     * 查询巡检员列表
     * 
     * @param inspector 巡检员
     * @return 巡检员集合
     */
    public List<Inspector> selectInspectorList(Inspector inspector);

    /**
     * 按工号查询巡检员
     */
    public Inspector selectInspectorByInspectorCode(String inspectorCode);

    /**
     * 新增巡检员
     * 
     * @param inspector 巡检员
     * @return 结果
     */
    public int insertInspector(Inspector inspector);

    /**
     * 修改巡检员
     * 
     * @param inspector 巡检员
     * @return 结果
     */
    public int updateInspector(Inspector inspector);

    /**
     * 删除巡检员
     * 
     * @param inspectorId 巡检员主键
     * @return 结果
     */
    public int deleteInspectorByInspectorId(Long inspectorId);

    /**
     * 批量删除巡检员
     * 
     * @param inspectorIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteInspectorByInspectorIds(Long[] inspectorIds);
}
