package edu.nxu.miaoji.dto;

/** 嵌套在档案、投喂记录中的最小用户信息，不包含口令或会话凭据。 */
public record UserBrief(Long id, String nickname) {
}
