package de.mel.serve.cache;

import de.mel.auth.tools.N;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

public class Page {
    private final PageFileReference pageFileReference;
    private ContentType contentType = ContentType.TEXT;
    private byte[] bytes;
    private final AtomicInteger counter = new AtomicInteger();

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
        if (this.bytes != null) {
            String text = N.rte(() -> Files.readString(this.pageFileReference.getFile().toPath(), StandardCharsets.UTF_8));
            this.bytes = text.getBytes(StandardCharsets.UTF_8);
        }
    }

    public Page incCounter() {
        this.counter.incrementAndGet();
        return this;
    }
}
