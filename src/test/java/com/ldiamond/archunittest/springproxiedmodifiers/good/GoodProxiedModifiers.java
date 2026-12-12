package com.ldiamond.archunittest.springproxiedmodifiers.good;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodProxiedModifiers {

    @Transactional
    public String saveAuthor(Long id) {
        return format(id);
    }

    @Cacheable("authors")
    protected String findAuthor(Long id) { // CGLIB proxies can override protected methods
        return format(id);
    }

    @Async
    public void sendEmail(Long id) {
        // this method intentionally does nothing
    }

    // private, final and static methods without proxied annotations are fine
    private String format(Long id) {
        return "Author " + id;
    }

    public final String name() {
        return "authors";
    }

    public static String prefix() {
        return "author-";
    }
}
