package com.lifemate.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 秒杀资格：同一用户同一优惠券只允许一个进行中的订单。 */
@Data
@TableName("tb_seckill_qualification")
public class SeckillQualification {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long voucherId;

    private Long orderId;

    private LocalDateTime createdAt;
}
