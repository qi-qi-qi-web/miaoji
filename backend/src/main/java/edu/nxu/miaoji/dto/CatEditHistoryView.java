package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;

/**
 * 一次编辑的只读留痕；fields 为便于前端展示的中文改动字段标签。
 */
public record CatEditHistoryView(Long id, UserBrief editor, LocalDateTime editedAt,
        String changedFields, String changeDetail) {
}
