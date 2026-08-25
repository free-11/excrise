package com.fitness.modules.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fitness.modules.exercise.entity.Exercise;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

public interface ExerciseMapper extends BaseMapper<Exercise> {

    /** History and plan views must still resolve names after logical deletion. */
    @Select("<script>SELECT id, name, name_en, category, tracking_type, muscle_group, muscle_secondary, equipment, description, image_url, is_custom, user_id, deleted, created_at FROM exercises WHERE id IN <foreach item='id' collection='ids' open='(' separator=',' close=')'>#{id}</foreach></script>")
    List<Exercise> selectBatchIdsIncludingDeleted(@Param("ids") Collection<Long> ids);
}
