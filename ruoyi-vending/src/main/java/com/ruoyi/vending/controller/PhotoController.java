package com.ruoyi.vending.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.vending.domain.Photo;
import com.ruoyi.vending.domain.PhotoReview;
import com.ruoyi.vending.service.IPhotoService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 陈列照片
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@RestController
@RequestMapping("/vending/photo")
public class PhotoController extends BaseController
{
    @Autowired
    private IPhotoService photoService;

    /**
     * 查询陈列照片列表
     * <p>没有指定排序时按拍摄时间从新到旧。照片只由演示数据产生，没有新增和删除的接口。
     */
    @PreAuthorize("@ss.hasPermi('vending:photo:list')")
    @GetMapping("/list")
    public TableDataInfo list(Photo photo)
    {
        startPage();
        List<Photo> list = photoService.selectPhotoList(photo);
        return getDataTable(list);
    }

    /**
     * 导出陈列照片列表
     * <p>导出符合条件的全部记录，不分页。
     */
    @PreAuthorize("@ss.hasPermi('vending:photo:export')")
    @Log(title = "陈列照片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Photo photo)
    {
        List<Photo> list = photoService.selectPhotoList(photo);
        ExcelUtil<Photo> util = new ExcelUtil<Photo>(Photo.class);
        util.exportExcel(response, list, "陈列照片数据");
    }

    /**
     * 获取陈列照片详细信息
     */
    @PreAuthorize("@ss.hasPermi('vending:photo:query')")
    @GetMapping(value = "/{photoId}")
    public AjaxResult getInfo(@PathVariable("photoId") Long photoId)
    {
        return success(photoService.selectPhotoByPhotoId(photoId));
    }

    /**
     * 审核陈列照片
     * <p>可以一次审核多张，但必须都是待审核：只要有一张已被审核或不存在，就返回 500 且全部不保存。审核后不能撤回。
     */
    @PreAuthorize("@ss.hasPermi('vending:photo:review')")
    @Log(title = "陈列照片", businessType = BusinessType.UPDATE)
    @PutMapping("/review")
    public AjaxResult review(@Validated @RequestBody PhotoReview review)
    {
        photoService.reviewPhotos(review, getUsername());
        return success();
    }
}
