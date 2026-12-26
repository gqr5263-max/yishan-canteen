package com.yishan.canteen.common;

import java.util.Map;

/**
 * 编码 -> 中文名称的字典转换工具，避免前端硬编码
 */
public final class DictUtil {

    private DictUtil() {
    }

    public static final Map<String, String> ROLE = Map.of(
            "ADMIN", "系统管理员",
            "STAFF", "饭堂员工",
            "COURIER", "配送员",
            "ELDER", "长者本人",
            "FAMILY", "长者家属"
    );

    public static final Map<String, String> MEAL_TYPE = Map.of(
            "BREAKFAST", "早餐",
            "LUNCH", "午餐",
            "DINNER", "晚餐"
    );

    public static final Map<String, String> ORDER_STATUS = Map.of(
            "PENDING", "待接单",
            "ACCEPTED", "已接单",
            "DELIVERING", "配送中",
            "COMPLETED", "已完成",
            "CANCELLED", "已取消"
    );

    public static final Map<String, String> DELIVERY_TYPE = Map.of(
            "DINE_IN", "堂食自取",
            "DELIVERY", "送餐上门"
    );

    public static String role(String code) {
        return ROLE.getOrDefault(code, code);
    }

    public static String mealType(String code) {
        return MEAL_TYPE.getOrDefault(code, code);
    }

    public static String orderStatus(String code) {
        return ORDER_STATUS.getOrDefault(code, code);
    }

    public static String deliveryType(String code) {
        return DELIVERY_TYPE.getOrDefault(code, code);
    }
}
