package com.ruoyi.vending.domain;

import java.util.Date;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 售货柜对象 vd_cabinet
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public class Cabinet extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 售货柜ID */
    private Long cabinetId;

    /** 柜机编号 */
    @Excel(name = "柜机编号")
    private String cabinetCode;

    /** 柜机名称 */
    @Excel(name = "柜机名称")
    private String cabinetName;

    /** 柜机类型（1常温 2冷藏 3冷冻） */
    @Excel(name = "柜机类型", readConverterExp = "1=常温,2=冷藏,3=冷冻")
    private String cabinetType;

    /** 所属片区 */
    @Excel(name = "所属片区")
    private String areaName;

    /** 投放地址 */
    @Excel(name = "投放地址")
    private String address;

    /** 货道数 */
    @Excel(name = "货道数")
    private Long slotCount;

    /** 场地联系人 */
    @Excel(name = "场地联系人")
    private String contactName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String contactPhone;

    /** 场地合同开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "场地合同开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date validFrom;

    /** 场地合同结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "场地合同结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date validUntil;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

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

    @NotBlank(message = "柜机编号不能为空")
    @Size(max = 32, message = "柜机编号不能超过32个字符")
    public String getCabinetCode() 
    {
        return cabinetCode;
    }

    public void setCabinetName(String cabinetName) 
    {
        this.cabinetName = cabinetName;
    }

    @NotBlank(message = "柜机名称不能为空")
    @Size(max = 64, message = "柜机名称不能超过64个字符")
    public String getCabinetName() 
    {
        return cabinetName;
    }

    public void setCabinetType(String cabinetType) 
    {
        this.cabinetType = cabinetType;
    }

    @NotBlank(message = "柜机类型不能为空")
    public String getCabinetType() 
    {
        return cabinetType;
    }

    public void setAreaName(String areaName) 
    {
        this.areaName = areaName;
    }

    @NotBlank(message = "所属片区不能为空")
    @Size(max = 32, message = "所属片区不能超过32个字符")
    public String getAreaName() 
    {
        return areaName;
    }

    public void setAddress(String address) 
    {
        this.address = address;
    }

    @Size(max = 200, message = "投放地址不能超过200个字符")
    public String getAddress() 
    {
        return address;
    }

    public void setSlotCount(Long slotCount) 
    {
        this.slotCount = slotCount;
    }

    @NotNull(message = "货道数不能为空")
    @Min(value = 1, message = "货道数应在1到200之间")
    @Max(value = 200, message = "货道数应在1到200之间")
    public Long getSlotCount() 
    {
        return slotCount;
    }

    public void setContactName(String contactName) 
    {
        this.contactName = contactName;
    }

    @Size(max = 32, message = "场地联系人不能超过32个字符")
    public String getContactName() 
    {
        return contactName;
    }

    public void setContactPhone(String contactPhone) 
    {
        this.contactPhone = contactPhone;
    }

    @Pattern(regexp = "(1\\d{10})?", message = "手机号码格式不正确")
    public String getContactPhone() 
    {
        return contactPhone;
    }

    public void setValidFrom(Date validFrom) 
    {
        this.validFrom = validFrom;
    }

    public Date getValidFrom() 
    {
        return validFrom;
    }

    public void setValidUntil(Date validUntil) 
    {
        this.validUntil = validUntil;
    }

    public Date getValidUntil() 
    {
        return validUntil;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("cabinetId", getCabinetId())
            .append("cabinetCode", getCabinetCode())
            .append("cabinetName", getCabinetName())
            .append("cabinetType", getCabinetType())
            .append("areaName", getAreaName())
            .append("address", getAddress())
            .append("slotCount", getSlotCount())
            .append("contactName", getContactName())
            .append("contactPhone", getContactPhone())
            .append("validFrom", getValidFrom())
            .append("validUntil", getValidUntil())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
