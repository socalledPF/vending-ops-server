package com.ruoyi.vending.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 陈列照片对象 vd_photo
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public class Photo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 照片ID */
    private Long photoId;

    /** 售货柜ID */
    @Excel(name = "售货柜ID")
    private Long cabinetId;

    /** 柜机编号 */
    @Excel(name = "柜机编号")
    private String cabinetCode;

    /** 陈列照片 */
    @Excel(name = "陈列照片")
    private String shelfImage;

    /** 拍摄时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "拍摄时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date shotTime;

    /** 识别商品数 */
    @Excel(name = "识别商品数")
    private Long productCount;

    /** 满陈率（%） */
    @Excel(name = "满陈率", readConverterExp = "%=")
    private BigDecimal fillRate;

    /** 识别置信度（%） */
    @Excel(name = "识别置信度", readConverterExp = "%=")
    private BigDecimal confidence;

    /** 审核状态（0待审核 1通过 2驳回） */
    @Excel(name = "审核状态", readConverterExp = "0=待审核,1=通过,2=驳回")
    private String reviewStatus;

    /** 驳回原因 */
    @Excel(name = "驳回原因")
    private String rejectReason;

    /** 审核人 */
    @Excel(name = "审核人")
    private String reviewer;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审核时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date reviewTime;

    public void setPhotoId(Long photoId) 
    {
        this.photoId = photoId;
    }

    public Long getPhotoId() 
    {
        return photoId;
    }

    public void setCabinetId(Long cabinetId) 
    {
        this.cabinetId = cabinetId;
    }

    public Long getCabinetId() 
    {
        return cabinetId;
    }

    public void setCabinetCode(String cabinetCode) 
    {
        this.cabinetCode = cabinetCode;
    }

    public String getCabinetCode() 
    {
        return cabinetCode;
    }

    public void setShelfImage(String shelfImage) 
    {
        this.shelfImage = shelfImage;
    }

    public String getShelfImage() 
    {
        return shelfImage;
    }

    public void setShotTime(Date shotTime) 
    {
        this.shotTime = shotTime;
    }

    public Date getShotTime() 
    {
        return shotTime;
    }

    public void setProductCount(Long productCount) 
    {
        this.productCount = productCount;
    }

    public Long getProductCount() 
    {
        return productCount;
    }

    public void setFillRate(BigDecimal fillRate) 
    {
        this.fillRate = fillRate;
    }

    public BigDecimal getFillRate() 
    {
        return fillRate;
    }

    public void setConfidence(BigDecimal confidence) 
    {
        this.confidence = confidence;
    }

    public BigDecimal getConfidence() 
    {
        return confidence;
    }

    public void setReviewStatus(String reviewStatus) 
    {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewStatus() 
    {
        return reviewStatus;
    }

    public void setRejectReason(String rejectReason) 
    {
        this.rejectReason = rejectReason;
    }

    public String getRejectReason() 
    {
        return rejectReason;
    }

    public void setReviewer(String reviewer) 
    {
        this.reviewer = reviewer;
    }

    public String getReviewer() 
    {
        return reviewer;
    }

    public void setReviewTime(Date reviewTime) 
    {
        this.reviewTime = reviewTime;
    }

    public Date getReviewTime() 
    {
        return reviewTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("photoId", getPhotoId())
            .append("cabinetId", getCabinetId())
            .append("cabinetCode", getCabinetCode())
            .append("shelfImage", getShelfImage())
            .append("shotTime", getShotTime())
            .append("productCount", getProductCount())
            .append("fillRate", getFillRate())
            .append("confidence", getConfidence())
            .append("reviewStatus", getReviewStatus())
            .append("rejectReason", getRejectReason())
            .append("reviewer", getReviewer())
            .append("reviewTime", getReviewTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
