package edu.nxu.miaoji.dto;

/** 登录成功返回一次性签发的对话 token 与页面展示所需的用户信息。 */
public record LoginResponse(String token, UserInfo user) {

    public record UserInfo(Long id, String username, String nickname, String avatarPath) {
    }
}
