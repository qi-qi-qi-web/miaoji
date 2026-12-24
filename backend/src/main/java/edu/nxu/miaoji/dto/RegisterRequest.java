package edu.nxu.miaoji.dto;

/**
 * 自主注册入参。只接收必要字段，不接收角色、创建时间或余额等可写元数据。
 */
public record RegisterRequest(String username, String nickname, String password) {
}
