package com.lifemate.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lifemate.entity.SeckillOutboxEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface ISeckillOutboxService extends IService<SeckillOutboxEvent> {

    void enqueue(String eventKey, String topic, String payload, LocalDateTime availableAt);

    List<SeckillOutboxEvent> findDue(int limit);

    boolean claim(Long id);

    void markSent(Long id);

    void release(Long id);

    void recoverStuck();
}
