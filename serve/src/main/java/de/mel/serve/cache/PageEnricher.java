package de.mel.serve.cache;

import de.mel.serve.context.QueryMap;

import java.util.*;
import java.util.stream.Collectors;

public class PageEnricher {
    private final PageCache cache;
    private final Page page;
    private final QueryMap queryMap;
    private List<PageReplacer> replacers = new ArrayList<>();

    public PageEnricher(PageCache cache, Page page, QueryMap queryMap) {
        this.cache = cache;
        this.page = page;
        this.queryMap = queryMap;
    }

    public Page getPage() {
        return page;
    }

    public PageEnricher withReplacer(PageReplacer replacer) {
        this.replacers.add(replacer);
        return this;
    }

    public void respond() {
        if (!queryMap.didCacheAnswer()) {
            Set<ReplacementPosition> remainingPositions = page.getReplacementTags().values().stream().flatMap(Collection::stream).collect(Collectors.toCollection(HashSet::new));
            this.replacers.forEach(r -> r.run(page, queryMap, remainingPositions));
            page.freeTempData();
            cache.respondPage(queryMap.wantsCached(), queryMap, page);
        }
    }
}
