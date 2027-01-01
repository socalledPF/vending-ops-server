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
import com.ruoyi.vending.domain.Inspector;
import com.ruoyi.vending.service.IInspectorService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 巡检员
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@RestController
@RequestMapping("/vending/inspector")
public class InspectorController extends BaseController
{
    @Autowired
    private IInspectorService inspectorService;

    /**
     * 查询巡检员列表
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:list')")
    @GetMapping("/list")
    public TableDataInfo list(Inspector inspector)
    {
        startPage();
        List<Inspector> list = inspectorService.selectInspectorList(inspector);
        return getDataTable(list);
    }

    /**
     * 导出巡检员列表
     * <p>导出符合条件的全部记录，不分页。
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:export')")
    @Log(title = "巡检员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Inspector inspector)
    {
        List<Inspector> list = inspectorService.selectInspectorList(inspector);
        ExcelUtil<Inspector> util = new ExcelUtil<Inspector>(Inspector.class);
        util.exportExcel(response, list, "巡检员数据");
    }

    /**
     * 导入巡检员
     * <p>逐行校验并保存：合格的行会存下来，有任何一行失败时 code 为 500。msg 是用 HTML 换行标签分隔的明细，列出失败的行与原因。
     * <p>按工号判断记录是否已存在。照片只能导出，不能导入。
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:import')")
    @Log(title = "巡检员", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<Inspector> util = new ExcelUtil<Inspector>(Inspector.class);
        List<Inspector> rows = util.importExcel(file.getInputStream());
        return success(inspectorService.importInspector(rows, updateSupport, getUsername()));
    }

    /**
     * 下载巡检员导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<Inspector> util = new ExcelUtil<Inspector>(Inspector.class);
        util.importTemplateExcel(response, "巡检员数据");
    }

    /**
     * 获取巡检员详细信息
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:query')")
    @GetMapping(value = "/{inspectorId}")
    public AjaxResult getInfo(@PathVariable("inspectorId") Long inspectorId)
    {
        return success(inspectorService.selectInspectorByInspectorId(inspectorId));
    }

    /**
     * 新增巡检员
     * <p>工号不能重复。
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:add')")
    @Log(title = "巡检员", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody Inspector inspector)
    {
        if (!inspectorService.checkInspectorCodeUnique(inspector))
        {
            return error("新增巡检员'" + inspector.getInspectorCode() + "'失败，工号已存在");
        }
        inspector.setCreateBy(getUsername());
        return toAjax(inspectorService.insertInspector(inspector));
    }

    /**
     * 修改巡检员
     * <p>工号不能重复。值为 null 或没有传的字段保持原样：文本可以传空字符串清空，日期不能清空。
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:edit')")
    @Log(title = "巡检员", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody Inspector inspector)
    {
        if (!inspectorService.checkInspectorCodeUnique(inspector))
        {
            return error("修改巡检员'" + inspector.getInspectorCode() + "'失败，工号已存在");
        }
        inspector.setUpdateBy(getUsername());
        return toAjax(inspectorService.updateInspector(inspector));
    }

    /**
     * 删除巡检员
     * <p>直接删除，不能恢复。一条也没有删掉时返回 500。
     */
    @PreAuthorize("@ss.hasPermi('vending:inspector:remove')")
    @Log(title = "巡检员", businessType = BusinessType.DELETE)
	@DeleteMapping("/{inspectorIds}")
    public AjaxResult remove(@PathVariable Long[] inspectorIds)
    {
        return toAjax(inspectorService.deleteInspectorByInspectorIds(inspectorIds));
    }
}
