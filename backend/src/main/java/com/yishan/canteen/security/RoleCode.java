package com.yishan.canteen.security;

/**
 * 角色编码常量（与数据库 sys_user.role 保持一致）
 */
public final class RoleCode {

    private RoleCode() {
    }

    /** 系统管理员 */
    public static final String ADMIN = "ADMIN";
    /** 饭堂员工（接单、核销、菜单维护） */
    public static final String STAFF = "STAFF";
    /** 配送员 */
    public static final String COURIER = "COURIER";
    /** 长者本人 */
    public static final String ELDER = "ELDER";
    /** 长者家属（可代订） */
    public static final String FAMILY = "FAMILY";
}
