package com.lifemate.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.lifemate.entity.SeckillQualification;
import com.lifemate.entity.SeckillVoucher;
import com.lifemate.entity.VoucherOrder;
import com.lifemate.mapper.SeckillQualificationMapper;
import com.lifemate.service.ISeckillOutboxService;
import com.lifemate.service.ISeckillVoucherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class VoucherOrderServiceImplTest {

    private final VoucherOrderServiceImpl service = spy(new VoucherOrderServiceImpl());
    private final ISeckillVoucherService seckillVoucherService = mock(ISeckillVoucherService.class);
    private final ISeckillOutboxService outboxService = mock(ISeckillOutboxService.class);
    private final SeckillQualificationMapper qualificationMapper = mock(SeckillQualificationMapper.class);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "seckillVoucherService", seckillVoucherService);
        ReflectionTestUtils.setField(service, "outboxService", outboxService);
        ReflectionTestUtils.setField(service, "qualificationMapper", qualificationMapper);
    }

    @Test
    void duplicateOrderDoesNotInsertOrDeductAgain() {
        VoucherOrder order = order();
        doReturn(order).when(service).getById(order.getId());

        service.handleSeckillOrder(JSONUtil.toJsonStr(order));

        verify(service, never()).save(any(VoucherOrder.class));
        verifyNoInteractions(qualificationMapper, outboxService, seckillVoucherService);
    }

    @Test
    void successfulOrderWritesQualificationAndTimeoutEvent() {
        doReturn(null).when(service).getById(1L);
        doReturn(true).when(service).save(any(VoucherOrder.class));
        UpdateChainWrapper<SeckillVoucher> stockUpdate = mock(UpdateChainWrapper.class, RETURNS_SELF);
        when(seckillVoucherService.update()).thenReturn(stockUpdate);
        when(stockUpdate.update()).thenReturn(true);

        service.handleSeckillOrder(JSONUtil.toJsonStr(order()));

        verify(qualificationMapper).insert(any(SeckillQualification.class));
        verify(outboxService).enqueue(eq("order-timeout:1"), eq("order-timeout-topic"), eq("1"), any(LocalDateTime.class));
    }

    @Test
    void stockUpdateFailureRollsBackAndDoesNotEnqueueTimeout() {
        doReturn(null).when(service).getById(1L);
        doReturn(true).when(service).save(any(VoucherOrder.class));
        UpdateChainWrapper<SeckillVoucher> stockUpdate = mock(UpdateChainWrapper.class, RETURNS_SELF);
        when(seckillVoucherService.update()).thenReturn(stockUpdate);
        when(stockUpdate.update()).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> service.handleSeckillOrder(JSONUtil.toJsonStr(order())));
        verify(outboxService, never()).enqueue(any(), any(), any(), any());
    }

    private VoucherOrder order() {
        VoucherOrder order = new VoucherOrder();
        order.setId(1L);
        order.setUserId(2L);
        order.setVoucherId(3L);
        order.setStatus(1);
        return order;
    }
}
