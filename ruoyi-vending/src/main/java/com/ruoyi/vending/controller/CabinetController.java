package com.ruoyi.vending.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.vending.domain.Cabinet;
import com.ruoyi.vending.service.ICabinetService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 售货柜
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@RestController
@RequestMapping("/vending/cabinet")
public class CabinetController extends BaseController
{
    @Autowired
    private ICabinetService cabinetService;

    /**
     * 查询售货柜列表
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:list')")
    @GetMapping("/list")
    public TableDataInfo list(Cabinet cabinet)
    {
        startPage();
        List<Cabinet> list = cabinetService.selectCabinetList(cabinet);
        return getDataTable(list);
    }

    /**
     * 导出售货柜列表
     * <p>导出符合条件的全部记录，不分页。
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:export')")
    @Log(title = "售货柜", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Cabinet cabinet)
    {
        List<Cabinet> list = cabinetService.selectCabinetList(cabinet);
        ExcelUtil<Cabinet> util = new ExcelUtil<Cabinet>(Cabinet.class);
        util.exportExcel(response, list, "售货柜数据");
    }

    /**
     * 导入售货柜
     * <p>逐行校验并保存：合格的行会存下来，有任何一行失败时 code 为 500。msg 是用 HTML 换行标签分隔的明细，列出失败的行与原因。
     * <p>按柜机编号判断记录是否已存在。
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:import')")
    @Log(title = "售货柜", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Cabinet> util = new ExcelUtil<Cabinet>(Cabinet.class);
        List<Cabinet> rows = util.importExcel(file.getInputStream());
        return success(cabinetService.importCabinet(rows, updateSupport, getUsername()));
    }

    /**
     * 下载售货柜导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<Cabinet> util = new ExcelUtil<Cabinet>(Cabinet.class);
        util.importTemplateExcel(response, "售货柜数据");
    }

    /**
     * 获取售货柜详细信息
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:query')")
    @GetMapping(value = "/{cabinetId}")
    public AjaxResult getInfo(@PathVariable("cabinetId") Long cabinetId)
    {
        return success(cabinetService.selectCabinetByCabinetId(cabinetId));
    }

    /**
     * 新增售货柜
     * <p>柜机编号不能重复。
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:add')")
    @Log(title = "售货柜", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody Cabinet cabinet)
    {
        if (!cabinetService.checkCabinetCodeUnique(cabinet))
        {
            return error("新增售货柜'" + cabinet.getCabinetCode() + "'失败，柜机编号已存在");
        }
        cabinet.setCreateBy(getUsername());
        return toAjax(cabinetService.insertCabinet(cabinet));
    }

    /**
     * 修改售货柜
     * <p>柜机编号不能重复。值为 null 或没有传的字段保持原样：文本可以传空字符串清空，日期不能清空。
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:edit')")
    @Log(title = "售货柜", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody Cabinet cabinet)
    {
        if (!cabinetService.checkCabinetCodeUnique(cabinet))
        {
            return error("修改售货柜'" + cabinet.getCabinetCode() + "'失败，柜机编号已存在");
        }
        cabinet.setUpdateBy(getUsername());
        return toAjax(cabinetService.updateCabinet(cabinet));
    }

    /**
     * 删除售货柜
     * <p>直接删除，不能恢复。一条也没有删掉时返回 500。
     */
    @PreAuthorize("@ss.hasPermi('vending:cabinet:remove')")
    @Log(title = "售货柜", businessType = BusinessType.DELETE)
	@DeleteMapping("/{cabinetIds}")
    public AjaxResult remove(@PathVariable Long[] cabinetIds)
    {
        return toAjax(cabinetService.deleteCabinetByCabinetIds(cabinetIds));
    }
}
