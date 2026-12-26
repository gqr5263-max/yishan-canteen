package com.yishan.canteen.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yishan.canteen.common.BizException;
import com.yishan.canteen.dto.PackageDTO;
import com.yishan.canteen.entity.MealPackage;
import com.yishan.canteen.mapper.MealPackageMapper;
import com.yishan.canteen.security.RoleCode;
import com.yishan.canteen.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 助餐套餐服务
 */
@Service
@RequiredArgsConstructor
public class PackageService {

    private final MealPackageMapper packageMapper;

    public List<MealPackage> list(String mealType, String keyword) {
        String role = UserContext.role();
        boolean manager = RoleCode.ADMIN.equals(role) || RoleCode.STAFF.equals(role);

        LambdaQueryWrapper<MealPackage> wrapper = Wrappers.<MealPackage>lambdaQuery()
                .eq(!manager, MealPackage::getStatus, 1)
                .eq(StringUtils.hasText(mealType), MealPackage::getMealType, mealType)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(MealPackage::getName, keyword)
                        .or().like(MealPackage::getDescription, keyword))
                .orderByAsc(MealPackage::getMealType)
                .orderByDesc(MealPackage::getId);
        return packageMapper.selectList(wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public MealPackage create(PackageDTO dto) {
        MealPackage entity = new MealPackage();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(1);
        entity.setCreatedAt(LocalDateTime.now());
        if (!StringUtils.hasText(entity.getSuitTag())) {
            entity.setSuitTag("普通");
        }
        packageMapper.insert(entity);
        return entity;
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BizException.of("状态取值不合法");
        }
        MealPackage existing = packageMapper.selectById(id);
        if (existing == null) {
            throw BizException.notFound("套餐不存在");
        }
        MealPackage update = new MealPackage();
        update.setId(id);
        update.setStatus(status);
        packageMapper.updateById(update);
    }

    public MealPackage getById(Long id) {
        MealPackage pkg = packageMapper.selectById(id);
        if (pkg == null) {
            throw BizException.notFound("套餐不存在");
        }
        return pkg;
    }
}
