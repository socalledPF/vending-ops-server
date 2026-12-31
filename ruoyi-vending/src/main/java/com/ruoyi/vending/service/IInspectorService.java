package com.ruoyi.vending.service;

import java.util.List;
import com.ruoyi.vending.domain.Inspector;

/**
 * 巡检员Service接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface IInspectorService 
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
     * 工号是否可用：没有被其他巡检员占用
     */
    public boolean checkInspectorCodeUnique(Inspector inspector);

    /**
     * 导入巡检员
     *
     * @param updateSupport 已存在时是否更新
     * @return 导入结果的提示
     */
    public String importInspector(List<Inspector> rows, boolean updateSupport, String operName);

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
     * 批量删除巡检员
     * 
     * @param inspectorIds 需要删除的巡检员主键集合
     * @return 结果
     */
    public int deleteInspectorByInspectorIds(Long[] inspectorIds);

    /**
     * 删除巡检员信息
     * 
     * @param inspectorId 巡检员主键
     * @return 结果
     */
    public int deleteInspectorByInspectorId(Long inspectorId);
}
