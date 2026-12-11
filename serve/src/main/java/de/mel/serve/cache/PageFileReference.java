package de.mel.serve.cache;

import java.io.File;

public class PageFileReference {
    private final File file;

    public PageFileReference(File file) {
        this.file = file;
    }

    public static PageFileReference of(String path) {
        try {
            File f = new File(PageFileReference.class.getResource(path).getFile());
            PageFileReference reference = new PageFileReference(f);
            return reference;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public File getFile() {
        return file;
    }
}
