package com.ratelimiting.limitRate.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ClientSideConfig;
import io.github.bucket4j.redis.jedis.cas.JedisBasedProxyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisClientConfig;
import redis.clients.jedis.JedisPooled;

import java.time.Duration;

@Configuration
public class Redisconfig {

    @Value("${spring.redis.cloud.host}")
    private String host;
    @Value("${spring.redis.cloud.port}")
    private int port;
    @Value("${spring.redis.cloud.password}")
    private String password;

    private final ObjectMapper objectMapper;

    public Redisconfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public JedisPooled connectRedis(){
        HostAndPort hostAndPort = new HostAndPort(host, port);

        JedisClientConfig config = DefaultJedisClientConfig.builder()
                .password(password)
                .ssl(false)
                .build();

        return new JedisPooled(hostAndPort, config);
    }

    @Bean
    public JedisBasedProxyManager<byte[]> proxyManager(JedisPooled jedisPooled){

       var expirationStrategy = ExpirationAfterWriteStrategy.basedOnTimeForRefillingBucketUpToMax(Duration.ofHours(1));
       var clientSideConfig = ClientSideConfig.getDefault().withExpirationAfterWriteStrategy(expirationStrategy);

        return JedisBasedProxyManager.builderFor(jedisPooled)
                .withClientSideConfig(clientSideConfig)
                .build();
    }
}