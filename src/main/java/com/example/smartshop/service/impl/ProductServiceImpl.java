package com.example.smartshop.service.impl;

import com.example.smartshop.entity.Product;
import com.example.smartshop.mapper.ProductMapper;
import com.example.smartshop.service.ProductService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 商品服务实现类（阶段五升级：双重缓存）
 * 第一层：Spring @Cacheable 声明式缓存（本地 ConcurrentHashMap）
 * 第二层：RedisTemplate 分布式缓存（手动控制 + 过期时间 + 日志）
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private static final String REDIS_PREFIX = "smartshop:product:";
    private static final long REDIS_TTL = 30; // Redis 缓存过期时间（分钟）

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // ==================== 声明式缓存 ====================

    /** 查询全部 — 使用声明式缓存，缓存名 products */
    @Override
    @Cacheable(value = "products", key = "'all'")
    public List<Product> findAll() {
        log.info("📦 [声明缓存-数据库] 查询全部商品");
        return productMapper.selectAllWithCategory();
    }

    /** 按 ID 查询 — 使用声明式缓存 */
    @Override
    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public Product findById(Long id) {
        log.info("📦 [声明缓存-数据库] 查询商品 id={}", id);
        // ===== Redis 分布式缓存（第二层）=====
        Product cached = getFromRedis(id);
        if (cached != null) {
            return cached;
        }
        Product product = productMapper.selectByIdWithCategory(id);
        if (product != null) {
            saveToRedis(id, product);
        }
        return product;
    }

    /** 新增 — 清除声明式缓存 */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public int add(Product product) {
        log.info("📦 [声明缓存-清除] 新增商品，清除 products 缓存");
        int rows = productMapper.insert(product);
        // 清除 Redis 中该商品的缓存
        deleteFromRedis(product.getId());
        return rows;
    }

    /** 更新 — 同时更新声明式缓存 */
    @Override
    @CachePut(value = "products", key = "#product.id")
    public int update(Product product) {
        log.info("📦 [声明缓存-更新] 更新商品 id={}", product.getId());
        int rows = productMapper.update(product);
        // 同步更新 Redis 缓存
        deleteFromRedis(product.getId());
        return rows;
    }

    /** 删除 — 清除声明式缓存 */
    @Override
    @CacheEvict(value = "products", allEntries = true)
    public int delete(Long id) {
        log.info("📦 [声明缓存-清除] 删除商品 id={}", id);
        int rows = productMapper.deleteById(id);
        // 清除 Redis 缓存
        deleteFromRedis(id);
        return rows;
    }

    @Override
    public PageInfo<Product> findByPage(int pageNum, int pageSize,
                                         String name, Long categoryId,
                                         BigDecimal minPrice, BigDecimal maxPrice) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.findByCondition(name, categoryId, minPrice, maxPrice);
        return new PageInfo<>(list);
    }

    // ==================== Redis 分布式缓存（第二层）====================

    /** 从 Redis 读取商品 */
    private Product getFromRedis(Long id) {
        try {
            String key = REDIS_PREFIX + id;
            Object obj = redisTemplate.opsForValue().get(key);
            if (obj instanceof Product) {
                log.info("✅ [Redis缓存命中] 商品 id={}", id);
                return (Product) obj;
            }
            log.info("❌ [Redis缓存未命中] 商品 id={}，查询数据库", id);
        } catch (Exception e) {
            log.warn("⚠️ Redis 连接异常，降级到数据库查询：{}", e.getMessage());
        }
        return null;
    }

    /** 将商品存入 Redis 并设置过期时间 */
    private void saveToRedis(Long id, Product product) {
        try {
            String key = REDIS_PREFIX + id;
            redisTemplate.opsForValue().set(key, product, REDIS_TTL, TimeUnit.MINUTES);
            log.info("💾 [Redis写入] 商品 id={}，过期时间={}分钟", id, REDIS_TTL);
        } catch (Exception e) {
            log.warn("⚠️ Redis 写入失败：{}", e.getMessage());
        }
    }

    /** 从 Redis 删除商品缓存 */
    private void deleteFromRedis(Long id) {
        try {
            String key = REDIS_PREFIX + id;
            Boolean deleted = redisTemplate.delete(key);
            log.info("🗑️ [Redis删除] 商品 id={}，结果={}", id, deleted);
        } catch (Exception e) {
            log.warn("⚠️ Redis 删除失败：{}", e.getMessage());
        }
    }
}
