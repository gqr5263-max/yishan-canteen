package com.yishan.canteen.common;

/**
 * 业务状态码常量
 */
public final class ResultCode {

    private ResultCode() {

    }

    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int TOO_MANY_REQUESTS = 429;
    public static final int SERVER_ERROR = 500;
}
