package com.ruoyi.vending.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.vending.domain.Recognition;
import com.ruoyi.vending.service.IRecognitionService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 识别参数Controller
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@RestController
@RequestMapping("/vending/recognition")
public class RecognitionController extends BaseController
{
    @Autowired
    private IRecognitionService recognitionService;

    /**
     * 查询识别参数列表
     */
    @PreAuthorize("@ss.hasPermi('vending:recognition:list')")
    @GetMapping("/list")
    public TableDataInfo list(Recognition recognition)
    {
        startPage();
        List<Recognition> list = recognitionService.selectRecognitionList(recognition);
        return getDataTable(list);
    }


    /**
     * 获取识别参数详细信息
     */
    @PreAuthorize("@ss.hasPermi('vending:recognition:query')")
    @GetMapping(value = "/{recognitionId}")
    public AjaxResult getInfo(@PathVariable("recognitionId") Long recognitionId)
    {
        return success(recognitionService.selectRecognitionByRecognitionId(recognitionId));
    }


    /**
     * 修改识别参数
     */
    @PreAuthorize("@ss.hasPermi('vending:recognition:edit')")
    @Log(title = "识别参数", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Recognition recognition)
    {
        recognition.setUpdateBy(getUsername());
        return toAjax(recognitionService.updateRecognition(recognition));
    }

}
