package com.ruoyi.vending.service.impl;

import java.util.List;
import jakarta.validation.Validator;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.bean.BeanValidators;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.vending.mapper.CabinetMapper;
import com.ruoyi.vending.domain.Cabinet;
import com.ruoyi.vending.service.ICabinetService;
import com.ruoyi.vending.support.RowImporter;

/**
 * 售货柜Service业务层处理
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@Service
public class CabinetServiceImpl implements ICabinetService 
{
    @Autowired
    private CabinetMapper cabinetMapper;

    @Autowired
    private Validator validator;

    /**
     * 查询售货柜
     * 
     * @param cabinetId 售货柜主键
     * @return 售货柜
     */
    @Override
    public Cabinet selectCabinetByCabinetId(Long cabinetId)
    {
        return cabinetMapper.selectCabinetByCabinetId(cabinetId);
    }

    /**
     * 查询售货柜列表
     * 
     * @param cabinet 售货柜
     * @return 售货柜
     */
    @Override
    public List<Cabinet> selectCabinetList(Cabinet cabinet)
    {
        return cabinetMapper.selectCabinetList(cabinet);
    }

    @Override
    public boolean checkCabinetCodeUnique(Cabinet cabinet)
    {
        Cabinet existing = cabinetMapper.selectCabinetByCabinetCode(cabinet.getCabinetCode());
        return existing == null || existing.getCabinetId().equals(cabinet.getCabinetId());
    }

    @Override
    public String importCabinet(List<Cabinet> rows, boolean updateSupport, String operName)
    {
        return RowImporter.run(rows, "柜机", Cabinet::getCabinetCode, row -> {
            BeanValidators.validateWithException(validator, row);
            Cabinet existing = cabinetMapper.selectCabinetByCabinetCode(row.getCabinetCode());
            if (existing == null)
            {
                row.setCreateBy(operName);
                insertCabinet(row);
                return true;
            }
            if (!updateSupport)
            {
                throw new ServiceException("柜机编号已存在");
            }
            row.setCabinetId(existing.getCabinetId());
            row.setUpdateBy(operName);
            updateCabinet(row);
            return false;
        });
    }

    /**
     * 新增售货柜
     * 
     * @param cabinet 售货柜
     * @return 结果
     */
    @Override
    public int insertCabinet(Cabinet cabinet)
    {
        cabinet.setCreateTime(DateUtils.getNowDate());
        return cabinetMapper.insertCabinet(cabinet);
    }

    /**
     * 修改售货柜
     * 
     * @param cabinet 售货柜
     * @return 结果
     */
    @Override
    public int updateCabinet(Cabinet cabinet)
    {
        cabinet.setUpdateTime(DateUtils.getNowDate());
        return cabinetMapper.updateCabinet(cabinet);
    }

    /**
     * 批量删除售货柜
     * 
     * @param cabinetIds 需要删除的售货柜主键
     * @return 结果
     */
    @Override
    public int deleteCabinetByCabinetIds(Long[] cabinetIds)
    {
        return cabinetMapper.deleteCabinetByCabinetIds(cabinetIds);
    }

    /**
     * 删除售货柜信息
     * 
     * @param cabinetId 售货柜主键
     * @return 结果
     */
    @Override
    public int deleteCabinetByCabinetId(Long cabinetId)
    {
        return cabinetMapper.deleteCabinetByCabinetId(cabinetId);
    }
}
