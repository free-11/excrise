package com.fitness.modules.plan;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.BusinessException;
import com.fitness.modules.exercise.mapper.ExerciseMapper;
import com.fitness.modules.exercise.entity.Exercise;
import com.fitness.modules.plan.dto.CreatePlanRequest;
import com.fitness.modules.plan.entity.Plan;
import com.fitness.modules.plan.entity.PlanDay;
import com.fitness.modules.plan.entity.PlanItem;
import com.fitness.modules.plan.mapper.PlanDayMapper;
import com.fitness.modules.plan.mapper.PlanItemMapper;
import com.fitness.modules.plan.mapper.PlanMapper;
import com.fitness.modules.plan.vo.PlanDetailVO;
import com.fitness.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanMapper planMapper;
    private final PlanDayMapper planDayMapper;
    private final PlanItemMapper planItemMapper;
    private final ExerciseMapper exerciseMapper;

    /** 创建计划 */
    @Transactional
    public Plan create(CreatePlanRequest req) {
        Long userId = UserContext.getUserId();
        Plan plan = new Plan();
        plan.setUserId(userId);
        plan.setName(req.getName());
        plan.setDescription(req.getDescription());
        plan.setFrequencyPerWeek(req.getFrequencyPerWeek());
        plan.setCurrentDayNo(1);
        // 首个计划自动设为启用
        Long count = planMapper.selectCount(new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId));
        plan.setIsActive(count == 0 ? 1 : 0);
        planMapper.insert(plan);
        saveDays(plan.getId(), req.getDays(), userId);
        return plan;
    }

    /** 更新计划（重建训练日与动作项） */
    @Transactional
    public Plan update(Long planId, CreatePlanRequest req) {
        Long userId = UserContext.getUserId();
        Plan plan = mustOwn(planId, userId);
        plan.setName(req.getName());
        plan.setDescription(req.getDescription());
        plan.setFrequencyPerWeek(req.getFrequencyPerWeek());
        planMapper.updateById(plan);
        // 删除旧训练日与动作项
        deleteDays(planId);
        saveDays(planId, req.getDays(), userId);
        if (plan.getCurrentDayNo() == null || plan.getCurrentDayNo() < 1
                || req.getDays() == null || plan.getCurrentDayNo() > req.getDays().size()) {
            plan.setCurrentDayNo(1);
            planMapper.updateById(plan);
        }
        return plan;
    }

    /** 启用计划 */
    public void activate(Long planId) {
        Long userId = UserContext.getUserId();
        mustOwn(planId, userId);
        Plan clear = new Plan();
        clear.setIsActive(0);
        planMapper.update(clear, new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId));
        Plan target = new Plan();
        target.setId(planId);
        target.setIsActive(1);
        if (mustOwn(planId, userId).getCurrentDayNo() == null) {
            target.setCurrentDayNo(1);
        }
        planMapper.updateById(target);
    }

    /** 当前启用计划详情 */
    public PlanDetailVO active() {
        Long userId = UserContext.getUserId();
        Plan plan = planMapper.selectOne(new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId)
                .eq(Plan::getIsActive, 1)
                .last("LIMIT 1"));
        return plan == null ? null : buildDetail(plan);
    }

    /** 计划列表 */
    public List<Plan> list() {
        Long userId = UserContext.getUserId();
        return planMapper.selectList(new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId)
                .orderByDesc(Plan::getIsActive)
                .orderByDesc(Plan::getUpdatedAt));
    }

    /** 计划详情 */
    public PlanDetailVO detail(Long planId) {
        Long userId = UserContext.getUserId();
        Plan plan = mustOwn(planId, userId);
        return buildDetail(plan);
    }

    /** 删除计划 */
    @Transactional
    public void delete(Long planId) {
        Long userId = UserContext.getUserId();
        Plan plan = mustOwn(planId, userId);
        boolean wasActive = Objects.equals(plan.getIsActive(), 1);
        deleteDays(planId);
        planMapper.deleteById(planId);
        if (wasActive) {
            List<Plan> remaining = planMapper.selectList(new LambdaQueryWrapper<Plan>()
                    .eq(Plan::getUserId, userId)
                    .orderByAsc(Plan::getId));
            if (remaining != null && !remaining.isEmpty()) {
                Plan next = remaining.get(0);
                next.setIsActive(1);
                if (next.getCurrentDayNo() == null || next.getCurrentDayNo() < 1) {
                    next.setCurrentDayNo(1);
                }
                planMapper.updateById(next);
            }
        }
    }

    private void saveDays(Long planId, List<CreatePlanRequest.PlanDayRequest> dayReqs, Long userId) {
        if (dayReqs == null || dayReqs.isEmpty()) {
            return;
        }
        int dayNo = 1;
        for (CreatePlanRequest.PlanDayRequest dayReq : dayReqs) {
            PlanDay day = new PlanDay();
            day.setPlanId(planId);
            day.setDayNo(dayNo++);
            day.setName(dayReq.getName());
            planDayMapper.insert(day);
            if (dayReq.getItems() == null || dayReq.getItems().isEmpty()) {
                continue;
            }
            int order = 0;
            for (CreatePlanRequest.PlanItemRequest itemReq : dayReq.getItems()) {
                Exercise exercise = exerciseMapper.selectById(itemReq.getExerciseId());
                if (exercise == null
                        || (exercise.getIsCustom() == 1 && !userId.equals(exercise.getUserId()))) {
                    throw new BusinessException(404, "动作不存在");
                }
                PlanItem item = new PlanItem();
                item.setPlanDayId(day.getId());
                item.setExerciseId(itemReq.getExerciseId());
                item.setSets(itemReq.getSets());
                item.setRepsTarget(itemReq.getRepsTarget());
                item.setSortOrder(order++);
                planItemMapper.insert(item);
            }
        }
    }

    private void deleteDays(Long planId) {
        List<PlanDay> days = planDayMapper.selectList(new LambdaQueryWrapper<PlanDay>()
                .eq(PlanDay::getPlanId, planId));
        if (!days.isEmpty()) {
            List<Long> dayIds = days.stream().map(PlanDay::getId).toList();
            planItemMapper.delete(new LambdaQueryWrapper<PlanItem>()
                    .in(PlanItem::getPlanDayId, dayIds));
            planDayMapper.deleteBatchIds(dayIds);
        }
    }

    private Plan mustOwn(Long planId, Long userId) {
        Plan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(404, "训练计划不存在");
        }
        return plan;
    }

    private PlanDetailVO buildDetail(Plan plan) {
        PlanDetailVO vo = new PlanDetailVO();
        vo.setId(plan.getId());
        vo.setName(plan.getName());
        vo.setDescription(plan.getDescription());
        vo.setFrequencyPerWeek(plan.getFrequencyPerWeek());
        vo.setIsActive(plan.getIsActive());
        vo.setCurrentDayNo(plan.getCurrentDayNo() == null ? 1 : plan.getCurrentDayNo());

        List<PlanDay> days = planDayMapper.selectList(new LambdaQueryWrapper<PlanDay>()
                .eq(PlanDay::getPlanId, plan.getId())
                .orderByAsc(PlanDay::getDayNo));
        if (days.isEmpty()) {
            vo.setDays(List.of());
            return vo;
        }
        List<Long> dayIds = days.stream().map(PlanDay::getId).toList();
        List<PlanItem> items = planItemMapper.selectList(new LambdaQueryWrapper<PlanItem>()
                .in(PlanItem::getPlanDayId, dayIds)
                .orderByAsc(PlanItem::getSortOrder));

        // 动作名称映射
        Map<Long, String> nameMap = new HashMap<>();
        items.forEach(i -> nameMap.putIfAbsent(i.getExerciseId(), ""));
        if (!nameMap.isEmpty()) {
            exerciseMapper.selectBatchIdsIncludingDeleted(nameMap.keySet())
                    .forEach(e -> nameMap.put(e.getId(), e.getName()));
        }

        Map<Long, List<PlanItem>> itemsByDay = new HashMap<>();
        items.forEach(i -> itemsByDay
                .computeIfAbsent(i.getPlanDayId(), k -> new java.util.ArrayList<>())
                .add(i));

        List<PlanDetailVO.PlanDayVO> dayVos = days.stream().map(d -> {
            PlanDetailVO.PlanDayVO dayVo = new PlanDetailVO.PlanDayVO();
            dayVo.setId(d.getId());
            dayVo.setDayNo(d.getDayNo());
            dayVo.setName(d.getName());
            List<PlanDetailVO.PlanItemVO> itemVos = itemsByDay
                    .getOrDefault(d.getId(), List.of()).stream()
                    .map(i -> {
                        PlanDetailVO.PlanItemVO itemVo = new PlanDetailVO.PlanItemVO();
                        itemVo.setId(i.getId());
                        itemVo.setExerciseId(i.getExerciseId());
                        itemVo.setExerciseName(nameMap.getOrDefault(i.getExerciseId(), ""));
                        itemVo.setSets(i.getSets());
                        itemVo.setRepsTarget(i.getRepsTarget());
                        return itemVo;
                    }).toList();
            dayVo.setItems(itemVos);
            return dayVo;
        }).toList();
        vo.setDays(dayVos);
        return vo;
    }

    /** Resolve the plan day that a new session should execute. */
    public SessionPlan resolveSessionPlan(Long userId, Long requestedPlanId, Long requestedPlanDayId) {
        if (requestedPlanDayId != null && requestedPlanId == null) {
            throw new BusinessException("指定训练日时必须同时提供计划");
        }
        Plan plan = requestedPlanId == null
                ? planMapper.selectOne(new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId)
                .eq(Plan::getIsActive, 1)
                .last("LIMIT 1"))
                : planMapper.selectById(requestedPlanId);
        if (plan == null) {
            if (requestedPlanId != null) throw new BusinessException(404, "训练计划不存在");
            return null;
        }
        if (!Objects.equals(plan.getUserId(), userId)) {
            throw new BusinessException(404, "训练计划不存在");
        }
        List<PlanDay> days = planDayMapper.selectList(new LambdaQueryWrapper<PlanDay>()
                .eq(PlanDay::getPlanId, plan.getId())
                .orderByAsc(PlanDay::getDayNo));
        if (days.isEmpty()) return null;

        PlanDay selected = requestedPlanDayId == null
                ? days.stream()
                .filter(d -> Objects.equals(d.getDayNo(), plan.getCurrentDayNo() == null ? 1 : plan.getCurrentDayNo()))
                .findFirst().orElse(days.get(0))
                : days.stream().filter(d -> Objects.equals(d.getId(), requestedPlanDayId)).findFirst().orElse(null);
        if (selected == null) throw new BusinessException(404, "计划训练日不存在");
        return new SessionPlan(plan.getId(), selected.getId(), selected.getDayNo());
    }

    /** Advance only the plan day that was actually used by the completed session. */
    @Transactional
    public void advanceAfterSession(Long userId, Long planId, Long planDayId) {
        if (planId == null || planDayId == null) return;
        Plan plan = planMapper.selectById(planId);
        if (plan == null || !Objects.equals(plan.getUserId(), userId)) return;
        List<PlanDay> days = planDayMapper.selectList(new LambdaQueryWrapper<PlanDay>()
                .eq(PlanDay::getPlanId, planId)
                .orderByAsc(PlanDay::getDayNo));
        if (days.isEmpty()) return;
        PlanDay used = days.stream().filter(d -> Objects.equals(d.getId(), planDayId)).findFirst().orElse(null);
        if (used == null) return;
        int index = days.indexOf(used);
        PlanDay next = days.get((index + 1) % days.size());
        Plan update = new Plan();
        update.setId(planId);
        update.setCurrentDayNo(next.getDayNo());
        planMapper.updateById(update);
    }

    public record SessionPlan(Long planId, Long planDayId, Integer dayNo) {
    }
}
