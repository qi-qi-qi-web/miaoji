package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;
import java.util.List;

/** 档案详情，包含相册与最近三条投喂；不返回实体关联图。 */
public record CatDetail(Long id, String name, String gender, String coatColor, String friendliness,
        String healthStatus, Integer sterilized, String lifeStatus, String coverPath, Long spotId,
        String spotName, UserBrief createdBy, LocalDateTime updatedAt, String personality,
        String relationshipNote, String story, SpotView spot, List<CatPhotoView> photos,
        List<FeedingLogView> recentFeedings, LocalDateTime createdAt) {
}
