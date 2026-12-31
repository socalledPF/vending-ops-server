package com.ruoyi.vending.mapper;

import java.util.List;
import com.ruoyi.vending.domain.Cabinet;

/**
 * 售货柜Mapper接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface CabinetMapper 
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
     * 按柜机编号查询售货柜
     */
    public Cabinet selectCabinetByCabinetCode(String cabinetCode);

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
     * 删除售货柜
     * 
     * @param cabinetId 售货柜主键
     * @return 结果
     */
    public int deleteCabinetByCabinetId(Long cabinetId);

    /**
     * 批量删除售货柜
     * 
     * @param cabinetIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCabinetByCabinetIds(Long[] cabinetIds);
}
