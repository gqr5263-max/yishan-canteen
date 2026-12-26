package com.yishan.canteen.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 文档配置
 * <p>
 * 声明 JWT Bearer 鉴权方案，Swagger UI 与 Apifox / Postman 导入后
 * 可直接在“认证”里填一次 token，全部接口自动携带 Authorization 头。
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI yishanOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("颐膳 · 社区长者饭堂助餐预约系统 API")
                        .version("1.0.0")
                        .description("""
                                共 18 个接口，除登录 / 注册外均需在请求头携带 token。

                                **调试步骤**
                                1. 先调 `POST /auth/login`，Body 传 {"username":"admin","password":"123456"}
                                2. 复制返回的 data.token
                                3. 点右上角 Authorize，粘贴 token（无需手动加 Bearer 前缀）
                                4. 之后所有接口自动带鉴权头

                                **演示账号**（密码统一 123456）
                                | 账号 | 角色 | 说明 |
                                |---|---|---|
                                | admin | 管理员 | 全部功能 |
                                | staff01 | 饭堂员工 | 档案、套餐、接单、配送 |
                                | courier01 | 配送员 | 配送工作台、核销 |
                                | elder01 | 长者本人 | 只能看自己名下档案与订单 |
                                | family01 | 家属 | 代长者下单、评价 |
                                """)
                        .contact(new Contact().name("颐膳项目组")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("本地开发环境")))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录接口返回的 token，直接粘贴即可")))
                // 全局默认要求鉴权；白名单接口（登录、注册、套餐列表等）实际不校验
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
