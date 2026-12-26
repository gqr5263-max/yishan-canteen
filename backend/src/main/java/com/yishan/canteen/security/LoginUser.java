package com.yishan.canteen.security;

/**
 * 当前登录用户信息（从 JWT 中解析而来，不查库，保证每次请求开销可控）
 */
public record LoginUser(Long userId, String username, String role, String realName) {

    public boolean hasRole(String... roles) {
        for (String r : roles) {
            if (r.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }
}
