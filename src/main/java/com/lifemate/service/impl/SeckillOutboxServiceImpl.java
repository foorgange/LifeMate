package com.lifemate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lifemate.entity.SeckillOutboxEvent;
import com.lifemate.mapper.SeckillOutboxEventMapper;
import com.lifemate.service.ISeckillOutboxService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeckillOutboxServiceImpl extends ServiceImpl<SeckillOutboxEventMapper, SeckillOutboxEvent>
        implements ISeckillOutboxService {

    @Override
    @Transactional
    public void enqueue(String eventKey, String topic, String payload, LocalDateTime availableAt) {
        SeckillOutboxEvent event = new SeckillOutboxEvent();
        event.setEventKey(eventKey);
        event.setTopic(topic);
        event.setPayload(payload);
        event.setStatus(0);
        event.setAvailableAt(availableAt);
        event.setRetryCount(0);
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());
        try {
            save(event);
        } catch (DuplicateKeyException ignored) {
            // 同一业务事件只允许投递一次；重复请求由业务幂等逻辑处理。
        }
    }

    @Override
    public List<SeckillOutboxEvent> findDue(int limit) {
        return list(new LambdaQueryWrapper<SeckillOutboxEvent>()
                .eq(SeckillOutboxEvent::getStatus, 0)
                .le(SeckillOutboxEvent::getAvailableAt, LocalDateTime.now())
                .orderByAsc(SeckillOutboxEvent::getAvailableAt)
                .last("limit " + limit));
    }

    @Override
    public boolean claim(Long id) {
        return update().eq("id", id).eq("status", 0)
                .set("status", 1).set("updated_at", LocalDateTime.now()).update();
    }

    @Override
    public void markSent(Long id) {
        update().eq("id", id).set("status", 2).set("updated_at", LocalDateTime.now()).update();
    }

    @Override
    public void release(Long id) {
        update().eq("id", id).set("status", 0)
                .setSql("retry_count = retry_count + 1")
                .set("updated_at", LocalDateTime.now()).update();
    }

    @Override
    public void recoverStuck() {
        update().eq("status", 1)
                .lt("updated_at", LocalDateTime.now().minusMinutes(5))
                .set("status", 0).set("updated_at", LocalDateTime.now()).update();
    }
}
