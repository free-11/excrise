package com.fitness.modules.weight;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.modules.weight.dto.CreateWeightRequest;
import com.fitness.modules.weight.entity.Weight;
import com.fitness.modules.weight.mapper.WeightMapper;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class WeightService {

    private final WeightMapper weightMapper;

    public Weight add(CreateWeightRequest req) {
        Long userId = UserContext.getUserId();
        Weight weight = new Weight();
        weight.setUserId(userId);
        weight.setWeightKg(req.getWeightKg());
        weight.setRecordDate(req.getRecordDate() == null ? LocalDate.now() : req.getRecordDate());
        weight.setNote(req.getNote());
        weightMapper.insert(weight);
        return weight;
    }

    public PageResult<Weight> list(long page, long size) {
        Long userId = UserContext.getUserId();
        Page<Weight> p = weightMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Weight>()
                        .eq(Weight::getUserId, userId)
                        .orderByDesc(Weight::getRecordDate));
        return new PageResult<>(p.getRecords(), p.getTotal(), page, size);
    }

    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        Weight weight = weightMapper.selectById(id);
        if (weight == null || !weight.getUserId().equals(userId)) {
            throw new BusinessException(404, "体重记录不存在");
        }
        weightMapper.deleteById(id);
    }
}
