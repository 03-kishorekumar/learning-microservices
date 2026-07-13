package com.learning.employee_service.Config;

// CacheManager is interface provided by Spring.
// Spring sees @Cacheable it communicates with CacheManager.
import org.springframework.cache.CacheManager;

// ConcurrentMapCacheManager - use to stores data inside java memory and Nothing is stored in MySQL.
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;     // Used to tell Spring to Create and manage this object as Bean.
import org.springframework.context.annotation.Configuration;     // Spring scans this class during startup.

@Configuration
public class CacheConfig
{

    // ConcurrentMapCacheManager - stores everything only in RAM.

    @Bean  // Execute this method and store returned object inside Spring Container.
    public CacheManager cacheManager()  // CacheManager - Its Return type and This method returns CacheManager object.
    {   // cacheManager() - Its Method name and Spring calls it automatically because of @Bean.

        // This creates new cache manager. ConcurrentMapCacheManager manager = new ConcurrentMapCacheManager();
        // But here creating it with two cache names. Spring creates cache manager with these names.
        return new ConcurrentMapCacheManager("employees", "departments");
    }

}

// Eg : User requests - GET /employees/1 - here Database is skipped.

//Controller
//↓
//Service
//↓
//@Cacheable
//↓
//CacheManager
//↓
//employees cache
//↓
//Found?
//↓
//YES
//↓
//Return Employee


// Suppose cache doesn't contain data.

//Controller
//↓
//Service
//↓
//CacheManager
//↓
//employees cache
//↓
//Not Found
//↓
//Repository
//↓
//Database
//↓
//Employee Object
//↓
//Store into employees cache
//↓
//Return response