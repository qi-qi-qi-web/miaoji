package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;

/** 列表、我的档案与详情共用的摘要字段；隐藏观猫点时 spot 信息为 null。 */
public record CatSummary(Long id, String name, String gender, String coatColor, String friendliness,
        String healthStatus, Integer sterilized, String lifeStatus, String coverPath, Long spotId,
        String spotName, UserBrief createdBy, LocalDateTime updatedAt) {
}
