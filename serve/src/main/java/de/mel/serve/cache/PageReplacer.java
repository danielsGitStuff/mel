package de.mel.serve.cache;

import de.mel.serve.context.QueryMap;

import java.util.*;
import java.util.function.BiFunction;

public class PageReplacer {
    private final String tagName;
    private final BiFunction<Page, QueryMap, String> modifier;

    public PageReplacer(String tagName, BiFunction<Page, QueryMap, String> modifier) {
        this.tagName = tagName;
        this.modifier = modifier;
    }

    public static PageReplacer of(String tagName, BiFunction<Page, QueryMap, String> modifier) {
        return new PageReplacer(tagName, modifier);
    }

    public void run(Page page, QueryMap queryMap, Set<ReplacementPosition> remainingPositions) {
        String pageString = page.getString();
        Map<String, List<ReplacementPosition>> replacementTags = page.getReplacementTags();
        List<ReplacementPosition> positions = replacementTags.getOrDefault(this.tagName, List.of());

        for (ReplacementPosition pos : positions) {
            String replacement = modifier.apply(page, queryMap);
            String pre = pageString.substring(0, pos.getIdxStart());
            String post = pageString.substring(pos.getIdxEnd());
            pageString = pre + replacement + post;
            int shift = replacement.length() - pos.getLength();
            pos.flagReplaced();
            remainingPositions.remove(pos);
            remainingPositions.forEach(other -> other.shift(pos.getIdxStart(), shift));
        }
        page.finalize(pageString);
    }
}
