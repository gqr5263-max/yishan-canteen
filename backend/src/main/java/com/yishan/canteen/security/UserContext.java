package com.yishan.canteen.security;

import com.yishan.canteen.common.BizException;

/**
 * 登录用户上下文：基于 ThreadLocal，请求结束后由拦截器清理，防止线程复用造成越权
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw BizException.unauthorized("登录状态已失效，请重新登录");
        }
        return user;
    }

    public static LoginUser getOrNull() {
        return HOLDER.get();
    }

    public static Long userId() {
        return get().userId();
    }

    public static String role() {
        return get().role();
    }

    public static boolean isAdmin() {
        return get().hasRole(RoleCode.ADMIN);
    }

    public static void clear() {
        HOLDER.remove();
    }
}
