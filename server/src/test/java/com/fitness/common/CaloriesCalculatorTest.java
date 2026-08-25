package com.fitness.common;

import com.fitness.modules.weight.entity.Weight;
import com.fitness.modules.weight.mapper.WeightMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * CaloriesCalculator 的真实公式验证测试。
 *
 * 依据 TDD 的 seam 原则：正被其他测试 mock 掉的纯逻辑组件，必须用独立 source of truth
 * 验证其计算正确性。这里 source of truth 是 MET 公式本身：
 * kcal = weight(kg) × minutes × 0.0175 × MET
 *
 * 参考 MET 值：
 * - 力量训练 = 6.0
 * - 有氧训练 = 8.0
 * - 拉伸放松 = 2.3
 */
@ExtendWith(MockitoExtension.class)
class CaloriesCalculatorTest {

    @Mock
    private WeightMapper weightMapper;

    // ── 新签名 calc(weight, strengthMin, cardioMin, stretchMin) ──

    @Test
    void strength_only_65kg_30min() {
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        // 65 × 30 × 0.0175 × 6.0 = 65 × 30 × 0.105 = 204.75 → 205
        int kcal = calc.calc(BigDecimal.valueOf(65), 30, 0, 0);
        assertEquals(205, kcal);
    }

    @Test
    void cardio_only_65kg_30min() {
        // 65 × 30 × 0.0175 × 8.0 = 65 × 30 × 0.14 = 273 → 273
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 0, 30, 0);
        assertEquals(273, kcal);
    }

    @Test
    void stretch_only_65kg_10min() {
        // 65 × 10 × 0.0175 × 2.3 = 65 × 10 × 0.04025 = 26.1625 → 26
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 0, 0, 10);
        assertEquals(26, kcal);
    }

    @Test
    void mixed_65kg_30strength_30cardio_10stretch() {
        // strength: 65×30×0.0175×6.0 = 204.75
        // cardio:   65×30×0.0175×8.0 = 273.00
        // stretch:  65×10×0.0175×2.3 =  26.1625
        // total: 204.75 + 273 + 26.1625 = 503.9125 → 504
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 30, 30, 10);
        assertEquals(504, kcal);
    }

    @Test
    void different_bodyweight_80kg_30min_strength() {
        // 80 × 30 × 0.0175 × 6.0 = 80 × 30 × 0.105 = 252 → 252
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(80), 30, 0, 0);
        assertEquals(252, kcal);
    }

    @Test
    void negative_minutes_clamped_to_zero() {
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), -5, -10, -3);
        assertEquals(0, kcal);
    }

    @Test
    void zero_minutes_returns_zero() {
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 0, 0, 0);
        assertEquals(0, kcal);
    }

    // ── 旧签名 calc(weight, totalMinutes, cardioMinutes) ──

    @Test
    void legacy_signature_60min_total_30min_cardio() {
        // 30min strength + 30min cardio
        // strength: 65×30×0.0175×6.0 = 204.75
        // cardio:   65×30×0.0175×8.0 = 273.00
        // total: 204.75 + 273 = 477.75 → 478
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 60, 30);
        assertEquals(478, kcal);
    }

    @Test
    void legacy_signature_all_strength_no_cardio() {
        // 45min 全部力量
        // 65×45×0.0175×6.0 = 65×45×0.105 = 307.125 → 307
        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        int kcal = calc.calc(BigDecimal.valueOf(65), 45, 0);
        assertEquals(307, kcal);
    }

    // ── latestWeightKg ──

    @Test
    void latestWeight_returns_recent_weight() {
        Weight w = new Weight();
        w.setUserId(1L);
        w.setWeightKg(BigDecimal.valueOf(72.5));
        when(weightMapper.selectList(any())).thenReturn(List.of(w));

        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        BigDecimal result = calc.latestWeightKg(1L);
        assertEquals(BigDecimal.valueOf(72.5), result);
    }

    @Test
    void latestWeight_returns_default_65_when_no_records() {
        when(weightMapper.selectList(any())).thenReturn(List.of());

        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        BigDecimal result = calc.latestWeightKg(1L);
        assertEquals(BigDecimal.valueOf(65), result);
    }

    @Test
    void latestWeight_returns_default_65_when_null_weight() {
        Weight w = new Weight();
        w.setUserId(1L);
        w.setWeightKg(null);
        when(weightMapper.selectList(any())).thenReturn(List.of(w));

        CaloriesCalculator calc = new CaloriesCalculator(weightMapper);
        BigDecimal result = calc.latestWeightKg(1L);
        assertEquals(BigDecimal.valueOf(65), result);
    }
}