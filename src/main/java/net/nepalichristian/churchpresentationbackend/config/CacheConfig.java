package net.nepalichristian.churchpresentationbackend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;

/**
 * Enables Spring caching (Redis by default, see spring.cache.* in application.properties).
 *
 * <p>Cache failures (e.g. Redis down or an incompatible cached value) are logged and treated as a
 * cache miss, so the API keeps serving from the database instead of returning 500.
 */
@Configuration
@EnableCaching
public class CacheConfig implements CachingConfigurer {

  public static final String SONGS = "songs";
  public static final String SONG_SUMMARIES = "songSummaries";
  public static final String SONG = "song";
  public static final String SONG_SEARCH = "songSearch";
  public static final String BOOK_INFO = "bookInfo";
  public static final String BIBLE_CHAPTER = "bibleChapter";

  private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

  @Override
  public CacheErrorHandler errorHandler() {
    return new CacheErrorHandler() {
      @Override
      public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
        log.warn("Cache get failed for {}::{} - falling back to database: {}", cache.getName(), key,
            e.getMessage());
      }

      @Override
      public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
        log.warn("Cache put failed for {}::{}: {}", cache.getName(), key, e.getMessage());
      }

      @Override
      public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
        log.warn("Cache evict failed for {}::{}: {}", cache.getName(), key, e.getMessage());
      }

      @Override
      public void handleCacheClearError(RuntimeException e, Cache cache) {
        log.warn("Cache clear failed for {}: {}", cache.getName(), e.getMessage());
      }
    };
  }
}
