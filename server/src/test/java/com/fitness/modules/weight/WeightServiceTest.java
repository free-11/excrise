package com.fitness.modules.weight;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.BusinessException;
import com.fitness.common.PageResult;
import com.fitness.modules.weight.dto.CreateWeightRequest;
import com.fitness.modules.weight.entity.Weight;
import com.fitness.modules.weight.mapper.WeightMapper;
import com.fitness.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * WeightService 行为测试——通过 public interface 验证，
 * 不 mock 自身内部逻辑，只 mock system boundary（WeightMapper）。
 */
@ExtendWith(MockitoExtension.class)
class WeightServiceTest {

    @Mock
    private WeightMapper weightMapper;

    private WeightService service;

    @BeforeEach
    void setUp() {
        service = new WeightService(weightMapper);
        UserContext.set(1L);
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    // ── add ──

    @Test
    void add_默认日期为今天() {
        when(weightMapper.insert(any(Weight.class))).thenAnswer(inv -> {
            inv.getArgument(0, Weight.class).setId(100L);
            return 1;
        });

        CreateWeightRequest req = new CreateWeightRequest();
        req.setWeightKg(BigDecimal.valueOf(70.5));

        Weight result = service.add(req);

        assertEquals(100L, result.getId());
        assertEquals(1L, result.getUserId());
        assertEquals(BigDecimal.valueOf(70.5), result.getWeightKg());
        assertEquals(LocalDate.now(), result.getRecordDate());
    }

    @Test
    void add_使用指定日期() {
        when(weightMapper.insert(any(Weight.class))).thenReturn(1);

        CreateWeightRequest req = new CreateWeightRequest();
        req.setWeightKg(BigDecimal.valueOf(68.0));
        req.setRecordDate(LocalDate.of(2026, 1, 15));
        req.setNote("早晨空腹");

        Weight result = service.add(req);

        assertEquals(LocalDate.of(2026, 1, 15), result.getRecordDate());
        assertEquals("早晨空腹", result.getNote());
    }

    // ── list ──

    @Test
    void list_按日期倒序分页() {
        Weight w1 = weight(1L, BigDecimal.valueOf(70.0), LocalDate.of(2026, 8, 1));
        Weight w2 = weight(2L, BigDecimal.valueOf(69.5), LocalDate.of(2026, 8, 5));
        Page<Weight> page = new Page<>(1, 10);
        page.setRecords(List.of(w2, w1));
        page.setTotal(2);
        when(weightMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);

        PageResult<Weight> result = service.list(1, 10);

        assertEquals(2, result.getRecords().size());
        assertEquals(2L, result.getTotal());
        assertEquals(LocalDate.of(2026, 8, 5), result.getRecords().get(0).getRecordDate());
    }

    // ── delete ──

    @Test
    void delete_本人记录可删除() {
        Weight mine = weight(10L, BigDecimal.valueOf(70.0), LocalDate.now());
        mine.setUserId(1L);
        when(weightMapper.selectById(10L)).thenReturn(mine);

        service.delete(10L);

        verify(weightMapper).deleteById(10L);
    }

    @Test
    void delete_他人记录抛404() {
        Weight others = weight(10L, BigDecimal.valueOf(70.0), LocalDate.now());
        others.setUserId(99L);
        when(weightMapper.selectById(10L)).thenReturn(others);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.delete(10L));
        assertEquals(404, ex.getCode());
        verify(weightMapper, never()).deleteById(anyLong());
    }

    @Test
    void delete_不存在的记录抛404() {
        when(weightMapper.selectById(999L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> service.delete(999L));
        assertEquals(404, ex.getCode());
        verify(weightMapper, never()).deleteById(anyLong());
    }

    private Weight weight(Long id, BigDecimal kg, LocalDate date) {
        Weight w = new Weight();
        w.setId(id);
        w.setUserId(1L);
        w.setWeightKg(kg);
        w.setRecordDate(date);
        return w;
    }
}
