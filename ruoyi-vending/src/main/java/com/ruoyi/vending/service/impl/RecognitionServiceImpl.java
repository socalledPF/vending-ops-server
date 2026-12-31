package com.ruoyi.vending.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.vending.mapper.RecognitionMapper;
import com.ruoyi.vending.domain.Recognition;
import com.ruoyi.vending.service.IRecognitionService;

/**
 * 识别参数Service业务层处理
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@Service
public class RecognitionServiceImpl implements IRecognitionService 
{
    @Autowired
    private RecognitionMapper recognitionMapper;

    /**
     * 查询识别参数
     * 
     * @param recognitionId 识别参数主键
     * @return 识别参数
     */
    @Override
    public Recognition selectRecognitionByRecognitionId(Long recognitionId)
    {
        return recognitionMapper.selectRecognitionByRecognitionId(recognitionId);
    }

    /**
     * 查询识别参数列表
     * 
     * @param recognition 识别参数
     * @return 识别参数
     */
    @Override
    public List<Recognition> selectRecognitionList(Recognition recognition)
    {
        return recognitionMapper.selectRecognitionList(recognition);
    }

    /**
     * 新增识别参数
     * 
     * @param recognition 识别参数
     * @return 结果
     */
    @Override
    public int insertRecognition(Recognition recognition)
    {
        recognition.setCreateTime(DateUtils.getNowDate());
        return recognitionMapper.insertRecognition(recognition);
    }

    /**
     * 修改识别参数
     * 
     * @param recognition 识别参数
     * @return 结果
     */
    @Override
    public int updateRecognition(Recognition recognition)
    {
        recognition.setUpdateTime(DateUtils.getNowDate());
        return recognitionMapper.updateRecognition(recognition);
    }

    /**
     * 批量删除识别参数
     * 
     * @param recognitionIds 需要删除的识别参数主键
     * @return 结果
     */
    @Override
    public int deleteRecognitionByRecognitionIds(Long[] recognitionIds)
    {
        return recognitionMapper.deleteRecognitionByRecognitionIds(recognitionIds);
    }

    /**
     * 删除识别参数信息
     * 
     * @param recognitionId 识别参数主键
     * @return 结果
     */
    @Override
    public int deleteRecognitionByRecognitionId(Long recognitionId)
    {
        return recognitionMapper.deleteRecognitionByRecognitionId(recognitionId);
    }
}
