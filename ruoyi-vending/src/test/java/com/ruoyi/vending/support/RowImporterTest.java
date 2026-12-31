package com.ruoyi.vending.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.exception.ServiceException;

class RowImporterTest
{
    @Test
    void reportsCreatedAndUpdatedRows()
    {
        String message = RowImporter.run(List.of("A1", "A2"), "柜机", row -> row, "A1"::equals);

        assertThat(message).isEqualTo("恭喜您，数据已全部导入成功！共 2 条，数据如下：<br/>1、柜机 A1 导入成功<br/>2、柜机 A2 更新成功");
    }

    @Test
    void savesTheOtherRowsWhenOneFails()
    {
        List<String> saved = new java.util.ArrayList<>();

        assertThatThrownBy(() -> RowImporter.run(List.of("A1", "bad", "A3"), "柜机", row -> row, row -> {
            if (row.equals("bad"))
            {
                throw new ServiceException("柜机编号已存在");
            }
            return saved.add(row);
        })).isInstanceOf(ServiceException.class)
            .hasMessage("很抱歉，导入失败！共 1 条数据格式不正确，错误如下：<br/>1、柜机 bad 导入失败：柜机编号已存在");
        assertThat(saved).containsExactly("A1", "A3");
    }

    @Test
    void rejectsAnEmptySheet()
    {
        assertThatThrownBy(() -> RowImporter.run(List.<String>of(), "柜机", row -> row, row -> true)).hasMessage("导入柜机数据不能为空！");
    }
}
