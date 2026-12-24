package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;

/** 投喂小记对外视图，记录人与登录昵称由服务端确定。 */
public record FeedingLogView(Long id, Long catId, String catName, UserBrief user, String foodType,
        String note, String photoPath, LocalDateTime fedAt, LocalDateTime createdAt) {
}
