package de.mel.serve.cache;

import de.mel.auth.tools.N;
import de.mel.serve.context.QueryMap;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PageCache {

    private final Map<String, Page> hash2page = new ConcurrentHashMap<>();

    private void answer(Page page, QueryMap queryMap) {
        N.rte(() -> {
            if (page.getContentType() != null)
                queryMap.getHttpExchange().getResponseHeaders().set("Content-Type", page.getContentType().getText());
            queryMap.getHttpExchange().sendResponseHeaders(200, page.getBytes().length == 0 ? -1 : page.getBytes().length);
            if (page.getBytes().length > 0)
                queryMap.getHttpExchange().getResponseBody().write(page.getBytes());
        });
        queryMap.getHttpExchange().close();
    }

    public void respondPage(boolean useCache, QueryMap queryMap, PageFileReference reference) {
        if (useCache) {
            String hash = queryMap.getHash();
            Page page = hash2page.computeIfAbsent(hash, h -> new Page(reference)).incCounter();
            this.answer(page, queryMap);
        } else {
            Page page = new Page(reference).incCounter();
            this.answer(page, queryMap);
        }
    }

    public void respondPage(boolean useCache, QueryMap queryMap, Page page) {
        if (useCache) {
            String hash = queryMap.getHash();
            hash2page.computeIfAbsent(hash, h -> page).incCounter();
            this.answer(page, queryMap);
        } else {
            page.incCounter();
            this.answer(page, queryMap);
        }
    }

    public boolean respondPage(QueryMap queryMap) {
        String hash = queryMap.getHash();
        Page page = hash2page.get(hash);
        if (page != null) {
            this.answer(page, queryMap);
            return true;
        }
        return false;
    }

    public boolean hasAnswer(QueryMap queryMap) {
        return this.hash2page.containsKey(queryMap.getHash());
    }

    public void registerAnswer(QueryMap queryMap, Page page) {
        this.hash2page.computeIfAbsent(queryMap.getHash(), s -> page);
    }
}
