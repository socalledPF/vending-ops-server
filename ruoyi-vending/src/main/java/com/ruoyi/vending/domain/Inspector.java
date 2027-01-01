package com.ruoyi.vending.domain;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.Type;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 巡检员对象 vd_inspector
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public class Inspector extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 巡检员ID */
    private Long inspectorId;

    /** 工号 */
    @Excel(name = "工号")
    private String inspectorCode;

    /** 姓名 */
    @Excel(name = "姓名")
    private String inspectorName;

    /** 手机号码 */
    @Excel(name = "手机号码")
    private String phone;

    /** 负责片区 */
    @Excel(name = "负责片区")
    private String areaName;

    /** 照片，只导出：表格里填不了照片，导入时空着的单元格会清掉已有的 */
    @Excel(name = "照片", type = Type.EXPORT)
    private String photoImage;

    /** 入职日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "入职日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date hireDate;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public void setInspectorId(Long inspectorId) 
    {
        this.inspectorId = inspectorId;
    }

    public Long getInspectorId() 
    {
        return inspectorId;
    }

    public void setInspectorCode(String inspectorCode) 
    {
        this.inspectorCode = inspectorCode;
    }

    @NotBlank(message = "工号不能为空")
    @Size(max = 32, message = "工号不能超过32个字符")
    public String getInspectorCode() 
    {
        return inspectorCode;
    }

    public void setInspectorName(String inspectorName) 
    {
        this.inspectorName = inspectorName;
    }

    @NotBlank(message = "姓名不能为空")
    @Size(max = 32, message = "姓名不能超过32个字符")
    public String getInspectorName() 
    {
        return inspectorName;
    }

    public void setPhone(String phone) 
    {
        this.phone = phone;
    }

    @NotBlank(message = "手机号码不能为空")
    @Pattern(regexp = "1\\d{10}", message = "手机号码格式不正确")
    public String getPhone() 
    {
        return phone;
    }

    public void setAreaName(String areaName) 
    {
        this.areaName = areaName;
    }

    @NotBlank(message = "负责片区不能为空")
    @Size(max = 32, message = "负责片区不能超过32个字符")
    public String getAreaName() 
    {
        return areaName;
    }

    public void setPhotoImage(String photoImage) 
    {
        this.photoImage = photoImage;
    }

    public String getPhotoImage() 
    {
        return photoImage;
    }

    public void setHireDate(Date hireDate) 
    {
        this.hireDate = hireDate;
    }

    public Date getHireDate() 
    {
        return hireDate;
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
            .append("inspectorId", getInspectorId())
            .append("inspectorCode", getInspectorCode())
            .append("inspectorName", getInspectorName())
            .append("phone", getPhone())
            .append("areaName", getAreaName())
            .append("photoImage", getPhotoImage())
            .append("hireDate", getHireDate())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
