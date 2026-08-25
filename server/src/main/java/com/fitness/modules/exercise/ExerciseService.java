package com.fitness.modules.exercise;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.modules.exercise.dto.CreateExerciseRequest;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseMapper exerciseMapper;

    /**
     * 动作库：内置 + 我的自定义；支持按分类/肌群过滤
     */
    public List<Exercise> list(String category, String muscleGroup) {
        Long userId = UserContext.getUserId();
        LambdaQueryWrapper<Exercise> wrapper = new LambdaQueryWrapper<>();
        // 内置动作（is_custom=0）对所有用户可见；自定义动作仅本人可见
        wrapper.and(w -> w.eq(Exercise::getIsCustom, 0).or(e -> e.eq(Exercise::getUserId, userId)));
        if (StringUtils.hasText(category)) {
            wrapper.eq(Exercise::getCategory, category);
        }
        if (StringUtils.hasText(muscleGroup)) {
            wrapper.eq(Exercise::getMuscleGroup, muscleGroup);
        }
        wrapper.orderByAsc(Exercise::getIsCustom).orderByAsc(Exercise::getId);
        List<Exercise> exercises = exerciseMapper.selectList(wrapper);
        exercises.forEach(e -> e.setTrackingType(normalizeTrackingType(e.getTrackingType(), e.getCategory())));
        return exercises;
    }

    public Exercise create(CreateExerciseRequest req) {
        Exercise exercise = new Exercise();
        exercise.setName(req.getName());
        exercise.setNameEn(null);
        exercise.setCategory(StringUtils.hasText(req.getCategory()) ? req.getCategory() : "训练");
        exercise.setTrackingType(normalizeTrackingType(req.getTrackingType(), exercise.getCategory()));
        exercise.setMuscleGroup(StringUtils.hasText(req.getMuscleGroup()) ? req.getMuscleGroup() : "其他");
        exercise.setEquipment(req.getEquipment());
        exercise.setDescription(req.getDescription());
        exercise.setImageUrl(req.getImageUrl());
        exercise.setIsCustom(1);
        exercise.setUserId(UserContext.getUserId());
        exerciseMapper.insert(exercise);
        return exercise;
    }

    /** Returns an exercise visible to the current user, rejecting private or deleted IDs. */
    public Exercise requireAccessible(Long id) {
        Exercise exercise = exerciseMapper.selectById(id);
        Long userId = UserContext.getUserId();
        if (exercise == null
                || (exercise.getIsCustom() == 1 && !userId.equals(exercise.getUserId()))) {
            throw new com.fitness.common.BusinessException(404, "动作不存在");
        }
        exercise.setTrackingType(normalizeTrackingType(exercise.getTrackingType(), exercise.getCategory()));
        return exercise;
    }

    public Exercise update(Long id, CreateExerciseRequest req) {
        Exercise exercise = exerciseMapper.selectById(id);
        if (exercise == null || exercise.getIsCustom() != 1
                || !UserContext.getUserId().equals(exercise.getUserId())) {
            throw new com.fitness.common.BusinessException(404, "只能修改自己创建的动作");
        }
        exercise.setName(req.getName().trim());
        exercise.setCategory(StringUtils.hasText(req.getCategory()) ? req.getCategory() : "训练");
        exercise.setTrackingType(normalizeTrackingType(req.getTrackingType(), exercise.getCategory()));
        exercise.setMuscleGroup(StringUtils.hasText(req.getMuscleGroup()) ? req.getMuscleGroup() : "其他");
        exercise.setEquipment(req.getEquipment());
        exercise.setDescription(req.getDescription());
        exercise.setImageUrl(req.getImageUrl());
        exerciseMapper.updateById(exercise);
        return exercise;
    }

    public static String normalizeTrackingType(String trackingType, String category) {
        if ("strength".equals(trackingType) || "reps".equals(trackingType)
                || "duration".equals(trackingType) || "cardio".equals(trackingType)
                || "stretch".equals(trackingType)) {
            return trackingType;
        }
        if ("有氧".equals(category)) return "cardio";
        if ("拉伸".equals(category)) return "stretch";
        return "strength";
    }

    public void delete(Long id) {
        Exercise exercise = exerciseMapper.selectById(id);
        if (exercise == null) {
            return;
        }
        // 仅允许删除自己的自定义动作
        if (exercise.getIsCustom() == 1
                && exercise.getUserId() != null
                && exercise.getUserId().equals(UserContext.getUserId())) {
            exerciseMapper.deleteById(id);
        }
    }
}
