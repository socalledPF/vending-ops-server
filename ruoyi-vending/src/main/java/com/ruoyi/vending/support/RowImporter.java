package com.ruoyi.vending.support;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.exception.ServiceException;

/**
 * 逐行导入，提示的格式与 RuoYi 的用户导入一致：成功的行保留，只要有失败就抛出异常并列出原因。
 */
public final class RowImporter
{
    private static final Logger log = LoggerFactory.getLogger(RowImporter.class);

    private RowImporter()
    {
    }

    /**
     * @param noun 提示里的名称，如“柜机”
     * @param label 取一行的编号
     * @param save 保存一行；新增返回 true，更新返回 false，不能保存时抛出异常
     */
    public static <T> String run(List<T> rows, String noun, Function<T, String> label, Predicate<T> save)
    {
        if (rows == null || rows.isEmpty())
        {
            throw new ServiceException("导入" + noun + "数据不能为空！");
        }
        int succeeded = 0;
        int failed = 0;
        StringBuilder successes = new StringBuilder();
        StringBuilder failures = new StringBuilder();
        for (T row : rows)
        {
            String name = noun + " " + label.apply(row);
            try
            {
                boolean created = save.test(row);
                successes.append("<br/>" + ++succeeded + "、" + name + (created ? " 导入成功" : " 更新成功"));
            }
            catch (Exception e)
            {
                failures.append("<br/>" + ++failed + "、" + name + " 导入失败：" + e.getMessage());
                log.warn("{} 导入失败", name, e);
            }
        }
        if (failed > 0)
        {
            throw new ServiceException("很抱歉，导入失败！共 " + failed + " 条数据格式不正确，错误如下：" + failures);
        }
        return "恭喜您，数据已全部导入成功！共 " + succeeded + " 条，数据如下：" + successes;
    }
}
