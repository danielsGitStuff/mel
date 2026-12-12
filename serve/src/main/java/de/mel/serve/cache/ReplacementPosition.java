package de.mel.serve.cache;

public class ReplacementPosition {
    private int idxStart, length;
    private boolean replaced = false;

    public ReplacementPosition(int idxStart, int length) {
        this.idxStart = idxStart;
        this.length = length;
    }

    public int getIdxStart() {
        return idxStart;
    }

    public int getIdxEnd() {
        return idxStart + length;
    }

    public ReplacementPosition shift(int otherIdsStart, int shift) {
        if (otherIdsStart < this.idxStart)
            this.idxStart += shift;
        return this;
    }

    public ReplacementPosition setLength(int length) {
        this.length = length;
        return this;
    }

    public int getLength() {
        return length;
    }

    public boolean isReplaced() {
        return replaced;
    }

    public ReplacementPosition flagReplaced() {
        this.replaced = true;
        return this;
    }
}
