package de.mel.serve.context;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.cache.Page;
import de.mel.serve.cache.PageCache;
import de.mel.serve.cache.PageEnricher;
import de.mel.serve.cache.PageFileReference;
import de.mel.sql.MD5er;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class QueryMap {


    private boolean useCache = false;
    private String hash;
    private boolean cacheAnswered = false;

    public boolean didCacheAnswer() {
        return cacheAnswered;
    }

    public boolean wantsCached(){
        return this.useCache;
    }

    public static Map<String, String> parse(String text) {
        Map<String, String> map = new LinkedHashMap<>();
        if (text == null) {
            return map;
        }
        for (String part : text.split("&")) {
            if (part.isEmpty()) {
                continue;
            }
            int splitIndex = part.indexOf('=');
            if (splitIndex < 0) {
                map.put(decode(part), "");
            } else {
                map.put(decode(part.substring(0, splitIndex)),
                        decode(part.substring(splitIndex + 1)));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    private final PageCache pageCache;
    private final HttpExchange httpExchange;
    private Map<String, String> map;

    public QueryMap(PageCache pageCache, HttpExchange httpExchange) {
        this.pageCache = pageCache;
        this.httpExchange = httpExchange;
    }

    public Map<String, String> getMap() {
        if (this.map == null)
            if ("GET".equals(httpExchange.getRequestMethod())) {
                this.map = parse(httpExchange.getRequestURI().getRawQuery());
            } else if ("POST".equals(httpExchange.getRequestMethod())) {
                this.map = parse(httpExchange.getRequestBody().toString());
            } else {
                throw new RuntimeException("Cannot turn parse QueryMap from httpExchange with request method '" + httpExchange.getRequestMethod() + "'.");
            }
        return map;
    }

    public HttpExchange getHttpExchange() {
        return httpExchange;
    }

    public boolean keyEquals(String key, String expectedValue) {
        String value = this.getMap().get(key);
        return Objects.equals(value, expectedValue);
    }

    public QueryMap respondCached() {
        assert pageCache != null;
        this.useCache = true;
        this.cacheAnswered = this.pageCache.respondPage(this);
        return this;
    }

    public void respondPage(PageFileReference reference) {
        this.pageCache.respondPage(this.useCache, this, reference);
    }

    public String getHash() {
        if (this.hash == null) {
            MD5er md5er = new MD5er();
            md5er.hash(this.httpExchange.getProtocol());
            md5er.hash(this.httpExchange.getRequestMethod());
            md5er.hash(this.httpExchange.getHttpContext().getPath());
            this.getMap().forEach((k, v) -> md5er.hash(k).hash(v));
            this.hash = md5er.digest();
        }
        return this.hash;
    }

    public PageEnricher loadPage(PageFileReference reference) {
        return new PageEnricher(this.pageCache, new Page(reference), this);
    }
}
