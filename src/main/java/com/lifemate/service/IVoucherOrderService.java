package com.lifemate.service;

import com.lifemate.dto.Result;
import com.lifemate.entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 秒杀订单服务接口。
 */
public interface IVoucherOrderService extends IService<VoucherOrder> {

    /** 秒杀下单：Redis+Lua 判资格，通过后写本地 outbox 异步落单 */
    Result seckillVoucher(Long voucherId);

    /** MQ 落单：事务内写资格、订单、扣库存和超时事件 */
    void handleSeckillOrder(String payload);

    /** MQ 关单补偿：恢复 Redis 库存与去重标记 */
    void handleSeckillCancel(String payload);

    /** 支付回调 */
    boolean payCallback(Long orderId);

    /** 超时关单 */
    boolean closeTimeoutOrder(Long orderId);
}
