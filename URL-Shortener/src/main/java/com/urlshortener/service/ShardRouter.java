package com.urlshortener.service;
import com.urlshortener.config.ShardContextHolder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ShardRouter {

    @Value("${sharding.total-shards}")
    private int totalShards;

    /**
     * Calculate shard ID based on short code using consistent hashing
     */
    public int getShardId(String shortCode) {
        // Use hashCode for consistent hashing
        int hash = shortCode.hashCode();
        // Ensure positive value
        int positiveHash = hash & Integer.MAX_VALUE;
        // Modulo to get shard
        return positiveHash % totalShards;
    }

    /**
     * Calculate shard ID based on numeric ID
     */
    public int getShardId(long id) {
        return (int) (id % totalShards);
    }

    /**
     * Set the shard context for the current thread
     */
    public void routeToShard(String shortCode) {
        int shardId = getShardId(shortCode);
        ShardContextHolder.setShardId(shardId);
    }

    /**
     * Set the shard context for the current thread
     */
    public void routeToShard(long id) {
        int shardId = getShardId(id);
        ShardContextHolder.setShardId(shardId);
    }

    /**
     * Clear shard routing
     */
    public void clearRouting() {
        ShardContextHolder.clear();
    }
}
