package com.ruoyi.vending.domain;

import static org.assertj.core.api.Assertions.assertThat;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import com.ruoyi.common.utils.poi.ExcelUtil;

class InspectorImportTest
{
    @Test
    void leavesThePhotoAlone() throws Exception
    {
        List<Inspector> rows = new ExcelUtil<>(Inspector.class)
                .importExcel(sheet(List.of("工号", "姓名", "照片"), List.of("XJ900", "测试", "")));

        assertThat(rows).singleElement().satisfies(row -> {
            assertThat(row.getInspectorCode()).isEqualTo("XJ900");
            // 更新语句跳过 null，空字符串则会清掉已有的照片。
            assertThat(row.getPhotoImage()).isNull();
        });
    }

    private ByteArrayInputStream sheet(List<String> header, List<String> values) throws Exception
    {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream())
        {
            var sheet = workbook.createSheet();
            Row first = sheet.createRow(0);
            Row second = sheet.createRow(1);
            for (int i = 0; i < header.size(); i++)
            {
                first.createCell(i).setCellValue(header.get(i));
                second.createCell(i).setCellValue(values.get(i));
            }
            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}
