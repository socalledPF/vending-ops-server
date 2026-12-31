package com.ruoyi.vending.service.impl;

import java.util.List;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.vending.mapper.PhotoMapper;
import com.ruoyi.vending.domain.Photo;
import com.ruoyi.vending.domain.PhotoReview;
import com.ruoyi.vending.service.IPhotoService;

/**
 * 陈列照片Service业务层处理
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
@Service
public class PhotoServiceImpl implements IPhotoService 
{
    @Autowired
    private PhotoMapper photoMapper;

    /**
     * 查询陈列照片
     * 
     * @param photoId 陈列照片主键
     * @return 陈列照片
     */
    @Override
    public Photo selectPhotoByPhotoId(Long photoId)
    {
        return photoMapper.selectPhotoByPhotoId(photoId);
    }

    /**
     * 查询陈列照片列表
     * 
     * @param photo 陈列照片
     * @return 陈列照片
     */
    @Override
    public List<Photo> selectPhotoList(Photo photo)
    {
        return photoMapper.selectPhotoList(photo);
    }

    /**
     * 新增陈列照片
     * 
     * @param photo 陈列照片
     * @return 结果
     */
    @Override
    public int insertPhoto(Photo photo)
    {
        photo.setCreateTime(DateUtils.getNowDate());
        return photoMapper.insertPhoto(photo);
    }

    /**
     * 修改陈列照片
     * 
     * @param photo 陈列照片
     * @return 结果
     */
    @Override
    public int updatePhoto(Photo photo)
    {
        photo.setUpdateTime(DateUtils.getNowDate());
        return photoMapper.updatePhoto(photo);
    }

    /**
     * 批量删除陈列照片
     * 
     * @param photoIds 需要删除的陈列照片主键
     * @return 结果
     */
    @Override
    public int deletePhotoByPhotoIds(Long[] photoIds)
    {
        return photoMapper.deletePhotoByPhotoIds(photoIds);
    }

    /**
     * 删除陈列照片信息
     * 
     * @param photoId 陈列照片主键
     * @return 结果
     */
    @Override
    public int deletePhotoByPhotoId(Long photoId)
    {
        return photoMapper.deletePhotoByPhotoId(photoId);
    }

    @Override
    @Transactional
    public void reviewPhotos(PhotoReview review, String reviewer)
    {
        List<Long> photoIds = review.photoIds().stream().distinct().toList();
        String reason = PhotoReview.REJECTED.equals(review.reviewStatus()) ? review.rejectReason() : null;
        if (photoMapper.reviewPendingPhotos(photoIds, review.reviewStatus(), reason, reviewer) != photoIds.size())
        {
            throw new ServiceException("照片已被审核或不存在，请刷新后重试");
        }
    }
}
