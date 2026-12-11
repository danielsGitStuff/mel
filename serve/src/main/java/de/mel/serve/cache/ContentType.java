package de.mel.serve.cache;

public enum ContentType {
    TEXT("text/html; charset=UTF-8"),
    PLAIN("text/plain; charset=UTF-8"),
    SVG("image/svg+xml"),
    WEBP("image/webp"),
    JPG("image/jpeg"),
    PNG("image/png");

    private final String text;

    ContentType(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
