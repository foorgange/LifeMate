package com.lifemate.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lifemate.dto.Result;
import com.lifemate.entity.ShopType;
import com.lifemate.mapper.ShopTypeMapper;
import com.lifemate.service.IShopTypeService;
import com.lifemate.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 店铺分类服务：优先从 Redis List 缓存读取，未命中时查库并回填缓存。
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result querySort() {
        String key = RedisConstants.SHOP_TYPE_KEY;
        // 1. 优先从 Redis 读取单个 JSON，避免 List 并发追加和永不过期
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(json)) {
            return Result.ok(JSONUtil.parseArray(json).toList(ShopType.class));
        }
        // 2. 未命中：查询数据库并按 sort 排序
        List<ShopType> shopTypes = query().orderByAsc("sort").list();
        if (shopTypes == null || shopTypes.isEmpty()) {
            return Result.fail("没有分类数据");
        }
        // 3. 单个 JSON + TTL 原子回填
        stringRedisTemplate.opsForValue().set(
                key, JSONUtil.toJsonStr(shopTypes), 30, TimeUnit.MINUTES);
        return Result.ok(shopTypes);
    }
}
