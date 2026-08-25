package com.fitness.modules.weight.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitness.modules.weight.entity.Weight;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WeightMapper extends BaseMapper<Weight> {
}
