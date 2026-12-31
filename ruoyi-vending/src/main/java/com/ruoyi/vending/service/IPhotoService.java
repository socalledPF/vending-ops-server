package com.ruoyi.vending.service;

import java.util.List;
import com.ruoyi.vending.domain.Photo;
import com.ruoyi.vending.domain.PhotoReview;

/**
 * 陈列照片Service接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface IPhotoService 
{
    /**
     * 查询陈列照片
     * 
     * @param photoId 陈列照片主键
     * @return 陈列照片
     */
    public Photo selectPhotoByPhotoId(Long photoId);

    /**
     * 查询陈列照片列表
     * 
     * @param photo 陈列照片
     * @return 陈列照片集合
     */
    public List<Photo> selectPhotoList(Photo photo);

    /**
     * 新增陈列照片
     * 
     * @param photo 陈列照片
     * @return 结果
     */
    public int insertPhoto(Photo photo);

    /**
     * 修改陈列照片
     * 
     * @param photo 陈列照片
     * @return 结果
     */
    public int updatePhoto(Photo photo);

    /**
     * 批量删除陈列照片
     * 
     * @param photoIds 需要删除的陈列照片主键集合
     * @return 结果
     */
    public int deletePhotoByPhotoIds(Long[] photoIds);

    /**
     * 删除陈列照片信息
     * 
     * @param photoId 陈列照片主键
     * @return 结果
     */
    public int deletePhotoByPhotoId(Long photoId);

    /**
     * 审核照片。只能审核待审核的照片；其中任何一张已被审核时全部不生效。
     */
    public void reviewPhotos(PhotoReview review, String reviewer);
}
