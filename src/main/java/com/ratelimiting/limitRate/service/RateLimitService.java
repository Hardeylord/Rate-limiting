package com.ratelimiting.limitRate.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.redis.jedis.cas.JedisBasedProxyManager;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class RateLimitService {

    private static final int REQUEST_PER_MINUTE=2;

//    Storage for buckets
    private final JedisBasedProxyManager<byte[]> proxyManager;

    public RateLimitService(JedisBasedProxyManager<byte[]> proxyManager) {
        this.proxyManager = proxyManager;
    }

    public Bucket resolveBucket(String key) {
        System.out.println("RESOLVING...");
        byte[] bucketKey = key.getBytes(StandardCharsets.UTF_8);
        BucketConfiguration createBucket = BucketConfiguration.builder()
                .addLimit(limit())
                .build();

        return proxyManager.builder().build(bucketKey, createBucket);
    }

    private Bandwidth limit() {
        return Bandwidth.builder()
                .capacity(REQUEST_PER_MINUTE)
                .refillIntervally(REQUEST_PER_MINUTE, Duration.ofMinutes(10))
                .build();
    }


}
