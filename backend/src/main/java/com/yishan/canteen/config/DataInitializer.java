package com.yishan.canteen.config;

import com.yishan.canteen.entity.SysUser;
import com.yishan.canteen.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 启动数据初始化：
 * 1 把SQL脚本中预置的明文密码统一加密为BCrypt，避免明文入库
 * 2 若用户表为空则兜底创建一个管理员账号，保证系统可用
 * 该逻辑具备幂等性，每次启动重复执行也不会有副作用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        List<SysUser> users = userMapper.selectList(null);
        int encrypted = 0;
        for (SysUser user : users) {
            if (isPlainText(user.getPassword())) {
                SysUser update = new SysUser();
                update.setId(user.getId());
                update.setPassword(passwordEncoder.encode(user.getPassword()));
                userMapper.updateById(update);
                encrypted++;
            }
        }
        if (encrypted > 0) {
            log.info("已将 {} 个账号的明文密码加密为 BCrypt", encrypted);
        }

        if (users.isEmpty()) {
            SysUser admin = new SysUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRealName("系统管理员");
            admin.setPhone("13800000001");
            admin.setRole("ADMIN");
            admin.setStatus(1);
            admin.setDeleted(0);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(admin);
            log.warn("用户表为空，已初始化默认管理员 admin / 123456，请登录后立即修改密码");
        }
    }

    private boolean isPlainText(String password) {
        return password != null
                && !password.startsWith("$2a$")
                && !password.startsWith("$2b$")
                && !password.startsWith("$2y$");
    }
}
