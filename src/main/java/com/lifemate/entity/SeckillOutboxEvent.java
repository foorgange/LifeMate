package com.lifemate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 本地事务 outbox：与业务数据同事务写入，由后台任务可靠投递到 RocketMQ。 */
@Data
@TableName("tb_seckill_outbox")
public class SeckillOutboxEvent {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String eventKey;

    private String topic;

    private String payload;

    /** 0=待发送，1=发送中，2=已发送 */
    private Integer status;

    private LocalDateTime availableAt;

    private Integer retryCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
