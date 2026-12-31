package com.ruoyi.vending.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 识别参数对象 vd_recognition
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public class Recognition extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 参数ID */
    private Long recognitionId;

    /** 柜机类型（1常温 2冷藏 3冷冻） */
    @Excel(name = "柜机类型", readConverterExp = "1=常温,2=冷藏,3=冷冻")
    private String cabinetType;

    /** 最低识别置信度 */
    @Excel(name = "最低识别置信度")
    private BigDecimal minConfidence;

    /** 重叠框合并阈值 */
    @Excel(name = "重叠框合并阈值")
    private BigDecimal overlapThreshold;

    /** 最小识别框（像素） */
    @Excel(name = "最小识别框", readConverterExp = "像=素")
    private Long minBoxSize;

    /** 单张最多识别数 */
    @Excel(name = "单张最多识别数")
    private Long maxBoxCount;

    /** 亮度下限 */
    @Excel(name = "亮度下限")
    private Long brightnessMin;

    /** 亮度上限 */
    @Excel(name = "亮度上限")
    private Long brightnessMax;

    /** 清晰度阈值 */
    @Excel(name = "清晰度阈值")
    private BigDecimal blurThreshold;

    /** 最大倾斜角度 */
    @Excel(name = "最大倾斜角度")
    private BigDecimal tiltMax;

    /** 缺货预警满陈率（%） */
    @Excel(name = "缺货预警满陈率", readConverterExp = "%=")
    private BigDecimal fillWarnRate;

    /** 缺货告警满陈率（%） */
    @Excel(name = "缺货告警满陈率", readConverterExp = "%=")
    private BigDecimal fillAlertRate;

    /** 允许错放数 */
    @Excel(name = "允许错放数")
    private Long misplaceTolerance;

    /** 转人工审核置信度（%） */
    @Excel(name = "转人工审核置信度", readConverterExp = "%=")
    private BigDecimal reviewBelow;

    /** 拍照间隔（分钟） */
    @Excel(name = "拍照间隔", readConverterExp = "分=钟")
    private Long captureInterval;

    /** 失败重试次数 */
    @Excel(name = "失败重试次数")
    private Long retryTimes;

    /** 识别超时（秒） */
    @Excel(name = "识别超时", readConverterExp = "秒=")
    private Long timeoutSeconds;

    public void setRecognitionId(Long recognitionId) 
    {
        this.recognitionId = recognitionId;
    }

    public Long getRecognitionId() 
    {
        return recognitionId;
    }

    public void setCabinetType(String cabinetType) 
    {
        this.cabinetType = cabinetType;
    }

    public String getCabinetType() 
    {
        return cabinetType;
    }

    public void setMinConfidence(BigDecimal minConfidence) 
    {
        this.minConfidence = minConfidence;
    }

    public BigDecimal getMinConfidence() 
    {
        return minConfidence;
    }

    public void setOverlapThreshold(BigDecimal overlapThreshold) 
    {
        this.overlapThreshold = overlapThreshold;
    }

    public BigDecimal getOverlapThreshold() 
    {
        return overlapThreshold;
    }

    public void setMinBoxSize(Long minBoxSize) 
    {
        this.minBoxSize = minBoxSize;
    }

    public Long getMinBoxSize() 
    {
        return minBoxSize;
    }

    public void setMaxBoxCount(Long maxBoxCount) 
    {
        this.maxBoxCount = maxBoxCount;
    }

    public Long getMaxBoxCount() 
    {
        return maxBoxCount;
    }

    public void setBrightnessMin(Long brightnessMin) 
    {
        this.brightnessMin = brightnessMin;
    }

    public Long getBrightnessMin() 
    {
        return brightnessMin;
    }

    public void setBrightnessMax(Long brightnessMax) 
    {
        this.brightnessMax = brightnessMax;
    }

    public Long getBrightnessMax() 
    {
        return brightnessMax;
    }

    public void setBlurThreshold(BigDecimal blurThreshold) 
    {
        this.blurThreshold = blurThreshold;
    }

    public BigDecimal getBlurThreshold() 
    {
        return blurThreshold;
    }

    public void setTiltMax(BigDecimal tiltMax) 
    {
        this.tiltMax = tiltMax;
    }

    public BigDecimal getTiltMax() 
    {
        return tiltMax;
    }

    public void setFillWarnRate(BigDecimal fillWarnRate) 
    {
        this.fillWarnRate = fillWarnRate;
    }

    public BigDecimal getFillWarnRate() 
    {
        return fillWarnRate;
    }

    public void setFillAlertRate(BigDecimal fillAlertRate) 
    {
        this.fillAlertRate = fillAlertRate;
    }

    public BigDecimal getFillAlertRate() 
    {
        return fillAlertRate;
    }

    public void setMisplaceTolerance(Long misplaceTolerance) 
    {
        this.misplaceTolerance = misplaceTolerance;
    }

    public Long getMisplaceTolerance() 
    {
        return misplaceTolerance;
    }

    public void setReviewBelow(BigDecimal reviewBelow) 
    {
        this.reviewBelow = reviewBelow;
    }

    public BigDecimal getReviewBelow() 
    {
        return reviewBelow;
    }

    public void setCaptureInterval(Long captureInterval) 
    {
        this.captureInterval = captureInterval;
    }

    public Long getCaptureInterval() 
    {
        return captureInterval;
    }

    public void setRetryTimes(Long retryTimes) 
    {
        this.retryTimes = retryTimes;
    }

    public Long getRetryTimes() 
    {
        return retryTimes;
    }

    public void setTimeoutSeconds(Long timeoutSeconds) 
    {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Long getTimeoutSeconds() 
    {
        return timeoutSeconds;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("recognitionId", getRecognitionId())
            .append("cabinetType", getCabinetType())
            .append("minConfidence", getMinConfidence())
            .append("overlapThreshold", getOverlapThreshold())
            .append("minBoxSize", getMinBoxSize())
            .append("maxBoxCount", getMaxBoxCount())
            .append("brightnessMin", getBrightnessMin())
            .append("brightnessMax", getBrightnessMax())
            .append("blurThreshold", getBlurThreshold())
            .append("tiltMax", getTiltMax())
            .append("fillWarnRate", getFillWarnRate())
            .append("fillAlertRate", getFillAlertRate())
            .append("misplaceTolerance", getMisplaceTolerance())
            .append("reviewBelow", getReviewBelow())
            .append("captureInterval", getCaptureInterval())
            .append("retryTimes", getRetryTimes())
            .append("timeoutSeconds", getTimeoutSeconds())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
