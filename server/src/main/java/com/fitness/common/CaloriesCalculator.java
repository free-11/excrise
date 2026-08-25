package com.fitness.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.modules.weight.entity.Weight;
import com.fitness.modules.weight.mapper.WeightMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 热量消耗估算（MET 代谢当量法）
 *
 * 算法依据：Ainsworth B E, Haskell W L, Herrmann S D, et al.
 * 2011 Compendium of Physical Activities: a second update of codes and MET values
 * (Med Sci Sports Exerc. 2011;43(8):1575-1581) 及 2024 第三版更新。
 *
 * 公式：kcal = MET × 体重(kg) × 时长(h) = 体重 × 分钟 × 0.0175 × MET
 * 参考 MET 值：
 * - 抗阻力量训练（resistance training, vigorous, code 02054）= 6.0
 * - 有氧跑步/骑行等一般强度（running, general, code 12020）= 8.0
 * - 拉伸放松（stretching, light, code 02010）= 2.3
 */
@Component
@RequiredArgsConstructor
public class CaloriesCalculator {

    private static final BigDecimal STRENGTH_MET = BigDecimal.valueOf(6.0);
    private static final BigDecimal CARDIO_MET = BigDecimal.valueOf(8.0);
    private static final BigDecimal STRETCH_MET = BigDecimal.valueOf(2.3);
    /** 1 MET 对应每公斤体重每分钟消耗 0.0175 kcal（安静代谢率 3.5 ml O2/kg/min） */
    private static final BigDecimal FACTOR = BigDecimal.valueOf(0.0175);
    /** 无体重记录时的默认体重(kg) */
    private static final BigDecimal DEFAULT_WEIGHT_KG = BigDecimal.valueOf(65);

    private final WeightMapper weightMapper;

    /** 最近一次体重(kg)，无记录返回默认 65 */
    public BigDecimal latestWeightKg(Long userId) {
        List<Weight> list = weightMapper.selectList(new LambdaQueryWrapper<Weight>()
                .eq(Weight::getUserId, userId)
                .orderByDesc(Weight::getRecordDate)
                .last("LIMIT 1"));
        if (list.isEmpty() || list.get(0).getWeightKg() == null) {
            return DEFAULT_WEIGHT_KG;
        }
        return list.get(0).getWeightKg();
    }

    /**
     * 按动作类型细分估算热量（kcal，四舍五入取整）
     *
     * @param weightKg     体重(kg)
     * @param strengthMin  力量训练时长(分钟)
     * @param cardioMin    有氧训练时长(分钟)
     * @param stretchMin   拉伸放松时长(分钟)
     */
    public int calc(BigDecimal weightKg, int strengthMin, int cardioMin, int stretchMin) {
        BigDecimal strength = weightKg
                .multiply(BigDecimal.valueOf(Math.max(0, strengthMin)))
                .multiply(FACTOR).multiply(STRENGTH_MET);
        BigDecimal cardio = weightKg
                .multiply(BigDecimal.valueOf(Math.max(0, cardioMin)))
                .multiply(FACTOR).multiply(CARDIO_MET);
        BigDecimal stretch = weightKg
                .multiply(BigDecimal.valueOf(Math.max(0, stretchMin)))
                .multiply(FACTOR).multiply(STRETCH_MET);
        return strength.add(cardio).add(stretch).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    /**
     * 兼容旧签名：总时长中除有氧外均按力量计算（无拉伸细分）
     *
     * @param weightKg     体重(kg)
     * @param totalMinutes 总时长(分钟)
     * @param cardioMinutes 其中含有的有氧时长(分钟)
     */
    public int calc(BigDecimal weightKg, int totalMinutes, int cardioMinutes) {
        return calc(weightKg, totalMinutes - cardioMinutes, cardioMinutes, 0);
    }
}
