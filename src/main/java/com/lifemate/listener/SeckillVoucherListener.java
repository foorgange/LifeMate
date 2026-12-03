package com.lifemate.listener;

import com.lifemate.service.IVoucherOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/** RocketMQ 秒杀订单消费者：事务化、幂等地落单并扣减数据库库存。 */
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "seckill-order-topic", consumerGroup = "seckill-order-consumer")
public class SeckillVoucherListener implements RocketMQListener<String> {

    private final IVoucherOrderService voucherOrderService;

    @Override
    public void onMessage(String msg) {
        voucherOrderService.handleSeckillOrder(msg);
    }
}
