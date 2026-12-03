package com.lifemate.listener;

import com.lifemate.service.IVoucherOrderService;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/** RocketMQ 关单补偿消费者：恢复 Redis 库存与用户去重标记。 */
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "seckill-cancel-topic", consumerGroup = "seckill-cancel-consumer")
public class SeckillCancelListener implements RocketMQListener<String> {

    private final IVoucherOrderService voucherOrderService;

    @Override
    public void onMessage(String msg) {
        voucherOrderService.handleSeckillCancel(msg);
    }
}
