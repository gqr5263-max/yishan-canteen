package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.common.PageResult;
import com.yishan.canteen.dto.ElderDTO;
import com.yishan.canteen.entity.ElderProfile;
import com.yishan.canteen.mapper.ElderProfileMapper;
import com.yishan.canteen.security.RoleCode;
import com.yishan.canteen.security.UserContext;
import com.yishan.canteen.vo.ElderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

/**
 * 长者档案服务。
 * 数据权限：管理员与饭堂员工可查看全部；长者本人与家属只能操作自己名下的档案。
 */
@Service
@RequiredArgsConstructor
public class ElderService {

    private final ElderProfileMapper elderMapper;

    public PageResult<ElderVO> page(long page, long size, String keyword, String community) {
        LambdaQueryWrapper<ElderProfile> wrapper = Wrappers.<ElderProfile>lambdaQuery()
                .eq(ElderProfile::getStatus, 1)
                .eq(StringUtils.hasText(community), ElderProfile::getCommunity, community)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(ElderProfile::getName, keyword)
                        .or().like(ElderProfile::getCommunity, keyword)
                        .or().like(ElderProfile::getPhone, keyword))
                .orderByDesc(ElderProfile::getId);

        String role = UserContext.role();
        if (RoleCode.ELDER.equals(role) || RoleCode.FAMILY.equals(role)) {
            wrapper.eq(ElderProfile::getUserId, UserContext.userId());
        }

        Page<ElderProfile> result = elderMapper.selectPage(new Page<>(page, size), wrapper);
        List<ElderVO> records = result.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(result.getTotal(), result.getCurrent(), result.getSize(), records);
    }

    @Transactional(rollbackFor = Exception.class)
    public ElderVO create(ElderDTO dto) {
        if (!StringUtils.hasText(dto.getIdCard())) {
            throw BizException.of("请输入长者身份证号");
        }
        assertIdCardAvailable(dto.getIdCard(), null);

        ElderProfile entity = new ElderProfile();
        BeanUtils.copyProperties(dto, entity);
        entity.setUserId(UserContext.userId());
        entity.setSubsidyBalance(java.math.BigDecimal.ZERO);
        entity.setStatus(1);
        entity.setCreatedAt(LocalDateTime.now());
        if (!StringUtils.hasText(entity.getHealthTag())) {
            entity.setHealthTag("普通");
        }
        if (!StringUtils.hasText(entity.getSubsidyType())) {
            entity.setSubsidyType("NONE");
        }
        elderMapper.insert(entity);
        return toVO(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public ElderVO update(Long id, ElderDTO dto) {
        ElderProfile existing = elderMapper.selectById(id);
        if (existing == null) {
            throw BizException.notFound("长者档案不存在");
        }
        if (!UserContext.isAdmin() && !existing.getUserId().equals(UserContext.userId())) {
            throw BizException.forbidden("只能修改自己名下的长者档案");
        }
        // 未填写身份证视为沿用原值（前端只持有脱敏数据，无法回填明文）
        boolean keepIdCard = !StringUtils.hasText(dto.getIdCard());
        if (!keepIdCard) {
            assertIdCardAvailable(dto.getIdCard(), id);
        }

        ElderProfile entity = new ElderProfile();
        BeanUtils.copyProperties(dto, entity);
        entity.setId(id);
        if (keepIdCard) {
            entity.setIdCard(null);
        }
        // 归属账号与补贴余额不允许通过档案编辑接口修改，避免越权变更
        entity.setUserId(null);
        entity.setSubsidyBalance(null);
        elderMapper.updateById(entity);
        return toVO(elderMapper.selectById(id));
    }

    private void assertIdCardAvailable(String idCard, Long excludeId) {
        Long count = elderMapper.selectCount(Wrappers.<ElderProfile>lambdaQuery()
                .eq(ElderProfile::getIdCard, idCard)
                .ne(excludeId != null, ElderProfile::getId, excludeId));
        if (count != null && count > 0) {
            throw BizException.of("该身份证号已建档，请勿重复添加");
        }
    }

    private ElderVO toVO(ElderProfile entity) {
        ElderVO vo = new ElderVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setIdCardMasked(maskIdCard(entity.getIdCard()));
        vo.setGenderName(entity.getGender() != null && entity.getGender() == 2 ? "女" : "男");
        if (entity.getBirthDate() != null) {
            vo.setAge(Period.between(entity.getBirthDate(), LocalDate.now()).getYears());
        }
        return vo;
    }

    /** 身份证脱敏：仅保留前 4 位与后 4 位 */
    private String maskIdCard(String idCard) {
        if (!StringUtils.hasText(idCard) || idCard.length() < 8) {
            return "****";
        }
        return idCard.substring(0, 4) + "**********" + idCard.substring(idCard.length() - 4);
    }
}
