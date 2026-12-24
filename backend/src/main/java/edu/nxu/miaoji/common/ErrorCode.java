package edu.nxu.miaoji.common;

/**
 * 与接口清单对应的业务状态码；与 HTTP 传输状态解耦。
 */
public enum ErrorCode {
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已失效"),
    FORBIDDEN(403, "无权限执行该操作"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "资源状态冲突"),
    PAYLOAD_TOO_LARGE(413, "上传文件超过大小限制"),
    INTERNAL_ERROR(500, "服务器内部错误，请稍后重试"),
    BAD_GATEWAY(502, "外部服务暂时不可用");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
