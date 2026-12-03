package com.lifemate.listener;

import com.lifemate.entity.SeckillOutboxEvent;
import com.lifemate.service.ISeckillOutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 可靠 outbox 发布器：业务事务提交后，由定时任务将事件投递到 RocketMQ。 */
@Component
@Slf4j
@RequiredArgsConstructor
public class OutboxPublisher {

    private final ISeckillOutboxService outboxService;
    private final RocketMQTemplate rocketMQTemplate;

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        outboxService.recoverStuck();
        for (SeckillOutboxEvent event : outboxService.findDue(100)) {
            if (!outboxService.claim(event.getId())) {
                continue;
            }
            try {
                if ("order-timeout-topic".equals(event.getTopic())) {
                    rocketMQTemplate.syncSend(
                            event.getTopic(),
                            MessageBuilder.withPayload(event.getPayload()).build(),
                            3000,
                            5
                    );
                } else {
                    rocketMQTemplate.convertAndSend(event.getTopic(), event.getPayload());
                }
                outboxService.markSent(event.getId());
            } catch (Exception e) {
                outboxService.release(event.getId());
                log.warn("outbox 事件投递失败，eventId={} topic={}", event.getId(), event.getTopic(), e);
            }
        }
    }
}
