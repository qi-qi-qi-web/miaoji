package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;

/** 新增投喂记录请求；记录人和创建时间由当前会话与服务器确定。 */
public record FeedingLogRequest(Long catId, String foodType, String note, String photoPath,
        LocalDateTime fedAt) {
}
