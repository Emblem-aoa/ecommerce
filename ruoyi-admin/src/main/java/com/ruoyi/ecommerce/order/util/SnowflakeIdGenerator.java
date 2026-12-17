package com.ruoyi.ecommerce.order.util;

import org.springframework.stereotype.Component;

/**
 * 雪花算法订单号生成器
 * <p>
 * 结构：1 位符号位 + 41 位时间戳 + 5 位数据中心 + 5 位机器号 + 12 位序列号 = 64 位 long。
 * 订单号不得直接暴露自增主键，此工具用于生成全局唯一的业务订单号。
 *
 * @author 胡灵玉
 */
@Component
public class SnowflakeIdGenerator
{
    /** 起始时间戳（2026-01-01 00:00:00） */
    private static final long EPOCH = 1767225600000L;

    /** 各段位数 */
    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    /** 序列号掩码 */
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    /** 移位量 */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    /** 当前机器标识（可通过配置修改，这里单机默认 1/1） */
    private long workerId = 1L;
    private long datacenterId = 1L;

    private long sequence = 0L;
    private long lastTimestamp = -1L;

    /**
     * 生成下一个全局唯一 ID
     */
    public synchronized long nextId()
    {
        long timestamp = System.currentTimeMillis();
        if (timestamp < lastTimestamp)
        {
            throw new IllegalStateException("时钟回拨，无法生成订单号");
        }
        if (timestamp == lastTimestamp)
        {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0)
            {
                // 同一毫秒内序列号用尽，等待下一毫秒
                timestamp = waitNextMillis(lastTimestamp);
            }
        }
        else
        {
            sequence = 0L;
        }
        lastTimestamp = timestamp;

        return ((timestamp - EPOCH) << TIMESTAMP_LEFT_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    /**
     * 生成字符串形式的订单号
     */
    public String nextOrderNo()
    {
        return String.valueOf(nextId());
    }

    private long waitNextMillis(long lastTimestamp)
    {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= lastTimestamp)
        {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
