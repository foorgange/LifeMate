package com.lifemate.listener;

import com.lifemate.entity.SeckillOutboxEvent;
import com.lifemate.service.ISeckillOutboxService;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxPublisherTest {

    private final ISeckillOutboxService outbox = mock(ISeckillOutboxService.class);
    private final RocketMQTemplate rocketMQ = mock(RocketMQTemplate.class);
    private final OutboxPublisher publisher = new OutboxPublisher(outbox, rocketMQ);

    @Test
    void normalEventIsSentAndMarkedSent() {
        SeckillOutboxEvent event = event("seckill-order-topic", "payload");
        when(outbox.findDue(100)).thenReturn(Collections.singletonList(event));
        when(outbox.claim(1L)).thenReturn(true);

        publisher.publishPendingEvents();

        verify(rocketMQ).convertAndSend("seckill-order-topic", "payload");
        verify(outbox).markSent(1L);
    }

    @Test
    void timeoutEventUsesRocketMqDelayLevelFive() {
        SeckillOutboxEvent event = event("order-timeout-topic", "1");
        when(outbox.findDue(100)).thenReturn(Collections.singletonList(event));
        when(outbox.claim(1L)).thenReturn(true);

        publisher.publishPendingEvents();

        verify(rocketMQ).syncSend(eq("order-timeout-topic"), any(Message.class), eq(3000L), eq(5));
        verify(outbox).markSent(1L);
    }

    @Test
    void failedSendIsReleasedForRetry() {
        SeckillOutboxEvent event = event("seckill-order-topic", "payload");
        when(outbox.findDue(100)).thenReturn(Collections.singletonList(event));
        when(outbox.claim(1L)).thenReturn(true);
        doThrow(new RuntimeException("send failed")).when(rocketMQ)
                .convertAndSend("seckill-order-topic", "payload");

        publisher.publishPendingEvents();

        verify(outbox).release(1L);
    }

    private SeckillOutboxEvent event(String topic, String payload) {
        SeckillOutboxEvent event = new SeckillOutboxEvent();
        event.setId(1L);
        event.setTopic(topic);
        event.setPayload(payload);
        event.setAvailableAt(LocalDateTime.now());
        return event;
    }
}
