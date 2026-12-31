package com.ruoyi.vending.mapper;

import java.util.List;
import com.ruoyi.vending.domain.Recognition;

/**
 * 识别参数Mapper接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface RecognitionMapper 
{
    /**
     * 查询识别参数
     * 
     * @param recognitionId 识别参数主键
     * @return 识别参数
     */
    public Recognition selectRecognitionByRecognitionId(Long recognitionId);

    /**
     * 查询识别参数列表
     * 
     * @param recognition 识别参数
     * @return 识别参数集合
     */
    public List<Recognition> selectRecognitionList(Recognition recognition);

    /**
     * 新增识别参数
     * 
     * @param recognition 识别参数
     * @return 结果
     */
    public int insertRecognition(Recognition recognition);

    /**
     * 修改识别参数
     * 
     * @param recognition 识别参数
     * @return 结果
     */
    public int updateRecognition(Recognition recognition);

    /**
     * 删除识别参数
     * 
     * @param recognitionId 识别参数主键
     * @return 结果
     */
    public int deleteRecognitionByRecognitionId(Long recognitionId);

    /**
     * 批量删除识别参数
     * 
     * @param recognitionIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteRecognitionByRecognitionIds(Long[] recognitionIds);
}
