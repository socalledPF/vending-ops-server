package com.ruoyi.vending.domain;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.List;
import org.junit.jupiter.api.Test;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class PhotoReviewTest
{
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsAnApprovalAndARejectionWithAReason()
    {
        assertThat(messages(new PhotoReview(List.of(1L), "1", null))).isEmpty();
        assertThat(messages(new PhotoReview(List.of(1L, 2L), "2", "画面模糊"))).isEmpty();
    }

    @Test
    void rejectsIncompleteReviews()
    {
        assertThat(messages(new PhotoReview(List.of(1L), "2", " "))).containsExactly("请填写驳回原因");
        assertThat(messages(new PhotoReview(List.of(), "1", null))).containsExactly("请选择要审核的照片");
        assertThat(messages(new PhotoReview(List.of(1L), "0", null))).containsExactly("审核结论不正确");
        assertThat(messages(new PhotoReview(List.of(1L), null, null))).containsExactly("请选择审核结论");
    }

    private List<String> messages(PhotoReview review)
    {
        return validator.validate(review).stream().map(ConstraintViolation::getMessage).toList();
    }
}
