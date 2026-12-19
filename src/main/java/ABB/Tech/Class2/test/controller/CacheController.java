package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.entity.*;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import ABB.Tech.Class2.test.response.CacheStatsResponse;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.hibernate.stat.CacheRegionStatistics;
import org.hibernate.stat.Statistics;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Hidden
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
public class CacheController {

    private final EntityManagerFactory entityManagerFactory;
    private SessionFactory getSessionFactory(){
        return entityManagerFactory.unwrap(SessionFactory.class);
    }

    @GetMapping("/stats")
    public CacheStatsResponse getStats(){

        Statistics statistics = getSessionFactory().getStatistics();
        Map<String, CacheStatsResponse.RegionStats> regions = new LinkedHashMap<>();

        for (String regionName: statistics.getSecondLevelCacheRegionNames()){
            CacheRegionStatistics regionStatistics = statistics.getCacheRegionStatistics(regionName);

            regions.put(
                    regionName,
                    new CacheStatsResponse.RegionStats(
                            regionStatistics.getHitCount(),
                            regionStatistics.getMissCount(),
                            regionStatistics.getPutCount()
                    )
            );
        }

        return new CacheStatsResponse(
                statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(),
                statistics.getSecondLevelCachePutCount(),
                statistics.getQueryCacheHitCount(),
                statistics.getQueryCacheMissCount(),
                statistics.getQueryCachePutCount(),
                regions
        );
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAll() {
        getSessionFactory().getCache().evictAll();
        getSessionFactory().getCache().evictQueryRegions();
    }

    @DeleteMapping("/{region}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearRegion(@PathVariable String region) {

        switch (region.toLowerCase()){

            case "departments" ->
                    getSessionFactory().getCache()
                        .evictEntityData(Department.class);
            case "courses" ->
                    getSessionFactory().getCache()
                            .evictEntityData(Course.class);
            case "authors" ->
                    getSessionFactory().getCache()
                            .evictEntityData(Author.class);
            case "books" ->
                    getSessionFactory().getCache()
                            .evictEntityData(Book.class);
            case "author-books" ->
                    getSessionFactory().getCache()
                            .evictEntityData(AuthorBook.class);
            default ->
                throw new InvalidRequestException(ErrorCode.INVALID_CACHE_REGION, region);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/stats")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearStats() {
        getSessionFactory().getStatistics().clear();
    }
}
