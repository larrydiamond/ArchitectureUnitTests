package com.ldiamond.archunittest.springproxiedmodifiers.bad;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BadProxiedModifiers {

    @Transactional
    private String saveAuthor(Long id) { // the proxy cannot override a private method, so no transaction is started
        return "Jane Doe " + id;
    }

    @Cacheable("authors")
    public final String findAuthor(Long id) { // runs on the proxy instance itself, the cache is never consulted
        return "Jane Doe";
    }

    @Async
    public static void sendEmail(Long id) { // static calls never go through the proxy, so this runs synchronously
    }
}
