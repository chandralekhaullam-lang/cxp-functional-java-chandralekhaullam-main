package com.speechify.LRUCache;

/**
 *
 * Use the provided com.speechify.LRUCacheProviderTest in `src/test/java/LruCacheTest.java` to validate your
 * implementation.
 *
 * You may:
 *  - Read online API references for Java standard library or JVM collections.
 * You must not:
 *  - Read guides about how to code an LRU cache.
 */
import java.util.*;
public class LRUCacheProvider<T> implements LRUCache<T> {
    private  final int capacity;
    private final Map<String ,T> map;
    public LRUCacheProvider(int c) {
        
        this.capacity = c;
        this.map = new LinkedHashMap<String,T>(this.capacity,0.75f,true){
            @Override
            protected boolean removeEldestEntry(Map.Entry<String,T> eldest){
                return size()>LRUCacheProvider.this.capacity;
            }
            };
        
    }
      @Override
      public synchronized T get(String key){
        return this.map.get(key);
      }
      @Override
      public synchronized void set(String key, T val){
         this.map.put(key,val);
      }
    
    public static <T> LRUCache<T> createLRUCache(CacheLimits options)  {
         
       
      
            return new LRUCacheProvider<>(options.getMaxItemsCount());
       
    }
}
