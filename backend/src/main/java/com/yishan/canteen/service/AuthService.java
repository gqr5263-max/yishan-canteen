package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.common.DictUtil;
import com.yishan.canteen.common.ResultCode;
import com.yishan.canteen.dto.LoginDTO;
import com.yishan.canteen.dto.RegisterDTO;
import com.yishan.canteen.entity.SysUser;
import com.yishan.canteen.mapper.SysUserMapper;
import com.yishan.canteen.security.JwtUtil;
import com.yishan.canteen.vo.LoginVO;
import com.yishan.canteen.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 认证与账号服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** 登录失败计数器：[失败次数, 首次失败时间戳] */
    private final Map<String, long[]> failState = new ConcurrentHashMap<>();
    private static final int MAX_FAIL = 5;
    private static final long LOCK_MILLIS = 5 * 60 * 1000L;

    public LoginVO login(LoginDTO dto) {
        assertNotLocked(dto.getUsername());

        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername()));

        // 账号不存在与密码错误返回同一提示，避免被用于枚举有效账号
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            recordFail(dto.getUsername());
            throw BizException.of("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw BizException.forbidden("账号已被停用，请联系管理员");
        }

        failState.remove(dto.getUsername());

        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole(), user.getRealName());
        return new LoginVO(token, "Bearer", jwtUtil.getExpireSeconds(), toUserVO(user));
    }

    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterDTO dto) {
        Long sameName = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (sameName != null && sameName > 0) {
            throw BizException.of("该账号已被注册，请更换后重试");
        }
        Long samePhone = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getPhone, dto.getPhone()));
        if (samePhone != null && samePhone > 0) {
            throw BizException.of("该手机号已绑定其他账号");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);

        log.info("新用户注册成功：{}（{}）", user.getUsername(), user.getRole());
        return toUserVO(user);
    }

    public UserVO getProfile(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("账号不存在");
        }
        return toUserVO(user);
    }

    private UserVO toUserVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setRoleName(DictUtil.role(user.getRole()));
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        return vo;
    }

    private void assertNotLocked(String username) {
        long[] state = failState.get(username);
        if (state == null) {
            return;
        }
        synchronized (state) {
            if (state[0] >= MAX_FAIL && System.currentTimeMillis() - state[1] < LOCK_MILLIS) {
                throw new BizException(ResultCode.TOO_MANY_REQUESTS, "密码错误次数过多，请 5 分钟后再试");
            }
            if (System.currentTimeMillis() - state[1] >= LOCK_MILLIS) {
                failState.remove(username);
            }
        }
    }

    private void recordFail(String username) {
        failState.compute(username, (k, v) -> {
            if (v == null || System.currentTimeMillis() - v[1] >= LOCK_MILLIS) {
                return new long[]{1, System.currentTimeMillis()};
            }
            v[0] = v[0] + 1;
            return v;
        });
    }
}
