package de.mel.serve.cache;

import de.mel.auth.tools.N;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Page {

    private final PageFileReference pageFileReference;
    private ContentType contentType = ContentType.TEXT;
    private byte[] bytes;
    private String string;
    private final AtomicInteger counter = new AtomicInteger();
    private Map<String, List<ReplacementPosition>> tagName2position;

    public Page(PageFileReference pageFileReference) {
        this.pageFileReference = pageFileReference;
    }

    public PageFileReference getPageFileReference() {
        return pageFileReference;
    }

    public ContentType getContentType() {
        return contentType;
    }

    public byte[] getBytes() {
        if (this.bytes == null) {
            this.buildBytes();
        }
        return this.bytes;
    }

    private synchronized void buildBytes() {
        if (this.bytes == null) {
            String text = N.rte(() -> Files.readString(this.pageFileReference.getFile().toPath(), StandardCharsets.UTF_8));
            this.bytes = text.getBytes(StandardCharsets.UTF_8);
        }
    }

    public Page incCounter() {
        this.counter.incrementAndGet();
        return this;
    }

    public Map<String, List<ReplacementPosition>> getReplacementTags() {
        if (this.tagName2position == null) {
            this.tagName2position = TagScanner.scanReplacementTags(this.getString());
        }
        return this.tagName2position;
    }

    public String getString() {
        if (this.string == null) {
            this.string = new String(this.getBytes(), StandardCharsets.UTF_8);
        }
        return this.string;
    }

    public void freeTempData() {
        this.bytes = this.string.getBytes(StandardCharsets.UTF_8);
        this.tagName2position = null;
        this.string = null;
    }

    public Page setString(String string) {
        this.string = string;
        return this;
    }
}
