package de.mel.serve.cache;

import de.mel.auth.tools.N;
import de.mel.serve.context.QueryMap;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PageCache {

    private final Map<String, Page> hash2page = new ConcurrentHashMap<>();

    private void returnPage(Page page, QueryMap queryMap) {
        N.rte(() -> {
            if (page.getContentType() != null)
                queryMap.getHttpExchange().getResponseHeaders().set("Content-Type", page.getContentType().getText());
            queryMap.getHttpExchange().sendResponseHeaders(200, page.getBytes().length == 0 ? -1 : page.getBytes().length);
            if (page.getBytes().length > 0)
                queryMap.getHttpExchange().getResponseBody().write(page.getBytes());
        });
    }

    public void respondPage(boolean useCache, QueryMap queryMap, PageFileReference reference) {
        if (useCache) {
            String hash = queryMap.getHash();
            Page page = hash2page.computeIfAbsent(hash, h -> new Page(reference)).incCounter();
            this.returnPage(page, queryMap);
        } else {
            Page page = new Page(reference).incCounter();
            this.returnPage(page, queryMap);
        }
    }
}
