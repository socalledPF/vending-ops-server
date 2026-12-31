package com.ruoyi.vending.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.vending.domain.Photo;

/**
 * 陈列照片Mapper接口
 * 
 * @author vending-ops
 * @date 2026-12-31
 */
public interface PhotoMapper 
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
     * 删除陈列照片
     * 
     * @param photoId 陈列照片主键
     * @return 结果
     */
    public int deletePhotoByPhotoId(Long photoId);

    /**
     * 批量删除陈列照片
     * 
     * @param photoIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePhotoByPhotoIds(Long[] photoIds);

    /**
     * 审核仍待审核的照片
     *
     * @return 实际更新的张数
     */
    public int reviewPendingPhotos(@Param("photoIds") List<Long> photoIds, @Param("reviewStatus") String reviewStatus,
            @Param("rejectReason") String rejectReason, @Param("reviewer") String reviewer);
}
