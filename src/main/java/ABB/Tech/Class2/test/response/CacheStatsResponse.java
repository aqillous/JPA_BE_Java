package ABB.Tech.Class2.test.response;

import java.util.Map;

public record CacheStatsResponse(
        long secondLevelCacheHintCount,
        long secondLevelCacheMissCount,
        long secondLevelCachePutCount,
        long queryCacheHitCount,
        long queryCacheMissCount,
        long queryCachePutCount,
        Map<String, RegionStats> regions
) {
    public record RegionStats(
            long hitCount,
            long missCount,
            long putCount
    ){}
}
