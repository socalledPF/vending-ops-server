package com.ruoyi.vending.domain;

import java.util.List;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 陈列照片的审核结论
 *
 * @param photoIds 照片ID，至少一个
 * @param reviewStatus 审核结论（1通过 2驳回）
 * @param rejectReason 驳回原因，驳回时必填
 */
public record PhotoReview(
        @NotEmpty(message = "请选择要审核的照片") List<Long> photoIds,
        @NotNull(message = "请选择审核结论") @Pattern(regexp = "[12]", message = "审核结论不正确") String reviewStatus,
        @Size(max = 200, message = "驳回原因不能超过200个字符") String rejectReason)
{
    public static final String REJECTED = "2";

    @JsonIgnore
    @AssertTrue(message = "请填写驳回原因")
    public boolean isReasonGiven()
    {
        return !REJECTED.equals(reviewStatus) || (rejectReason != null && !rejectReason.isBlank());
    }
}
