package com.panorama.repository;

import com.panorama.entity.PanoramaPreviewImages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PanoramaPreviewImagesRepository extends JpaRepository<PanoramaPreviewImages, Integer> {
    List<PanoramaPreviewImages> findByPanoramaIdOrderBySortOrderAsc(Integer panoramaId);
    void deleteByPanoramaId(Integer panoramaId);
    void deleteByPanoramaIdAndPreviewImageIdIn(Integer panoramaId, List<Integer> previewImageIds);
    List<PanoramaPreviewImages> findByPanoramaIdAndPreviewImageId(Integer panoramaId, Integer previewImageId);
    Integer findMaxSortOrderByPanoramaId(Integer panoramaId);
}
