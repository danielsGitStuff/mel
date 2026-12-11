package de.mel.serve;

import de.mel.serve.context.QueryMap;

public class Handled {
    private Exception exception;
    private boolean wasSuccessful = false;
    private boolean wasHandled = false;
    private QueryMap queryMap;

    public Handled setException(Exception exception) {
        this.exception = exception;
        return this;
    }

    public Handled setWasSuccessful(boolean wasSuccessful) {
        this.wasSuccessful = wasSuccessful;
        return this;
    }

    public Handled setWasHandled(boolean wasHandled) {
        this.wasHandled = wasHandled;
        return this;
    }

    public Handled setQueryMap(QueryMap queryMap) {
        this.queryMap = queryMap;
        return this;
    }

    public QueryMap getQueryMap() {
        return queryMap;
    }

    public boolean wasSuccessful() {
        return wasSuccessful;
    }

    public boolean wasHandled() {
        return wasHandled;
    }

    public Exception getException() {
        return exception;
    }
}
