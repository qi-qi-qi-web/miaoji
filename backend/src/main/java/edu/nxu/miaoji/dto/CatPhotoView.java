package edu.nxu.miaoji.dto;

import java.time.LocalDateTime;

/** 相册行，只暴露相对访问路径。 */
public record CatPhotoView(Long id, String path, String caption, Integer sortOrder, LocalDateTime createdAt) {
}
