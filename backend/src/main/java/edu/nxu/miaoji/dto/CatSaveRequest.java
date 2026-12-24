package edu.nxu.miaoji.dto;

import java.util.List;

/** 新建/全量更新档案的请求；字段合法性在 CatService 统一校验。 */
public record CatSaveRequest(String name, String gender, String coatColor, String personality,
        String friendliness, String healthStatus, Integer sterilized, String lifeStatus,
        String relationshipNote, String story, String coverPath, List<String> photoPaths, Long spotId) {
}
