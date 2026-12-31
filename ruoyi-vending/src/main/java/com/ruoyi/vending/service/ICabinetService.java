package com.ruoyi.vending.service;

import java.util.List;
import com.ruoyi.vending.domain.Cabinet;

/**
 * 售货柜Service接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface ICabinetService 
{
    /**
     * 查询售货柜
     * 
     * @param cabinetId 售货柜主键
     * @return 售货柜
     */
    public Cabinet selectCabinetByCabinetId(Long cabinetId);

    /**
     * 查询售货柜列表
     * 
     * @param cabinet 售货柜
     * @return 售货柜集合
     */
    public List<Cabinet> selectCabinetList(Cabinet cabinet);

    /**
     * 柜机编号是否可用：没有被其他售货柜占用
     */
    public boolean checkCabinetCodeUnique(Cabinet cabinet);

    /**
     * 导入售货柜
     *
     * @param updateSupport 已存在时是否更新
     * @return 导入结果的提示
     */
    public String importCabinet(List<Cabinet> rows, boolean updateSupport, String operName);

    /**
     * 新增售货柜
     * 
     * @param cabinet 售货柜
     * @return 结果
     */
    public int insertCabinet(Cabinet cabinet);

    /**
     * 修改售货柜
     * 
     * @param cabinet 售货柜
     * @return 结果
     */
    public int updateCabinet(Cabinet cabinet);

    /**
     * 批量删除售货柜
     * 
     * @param cabinetIds 需要删除的售货柜主键集合
     * @return 结果
     */
    public int deleteCabinetByCabinetIds(Long[] cabinetIds);

    /**
     * 删除售货柜信息
     * 
     * @param cabinetId 售货柜主键
     * @return 结果
     */
    public int deleteCabinetByCabinetId(Long cabinetId);
}
