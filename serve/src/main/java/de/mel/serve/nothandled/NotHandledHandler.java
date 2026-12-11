package de.mel.serve.nothandled;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.context.QueryMap;
import fun.with.interfaces.actions.ActionBiConsumer;

public class NotHandledHandler {
    boolean needsQueryMap = false;
    ActionBiConsumer<HttpExchange, QueryMap> f;

    public void handleNotFound(HttpExchange ex, QueryMap queryMap) {
        try {
            this.f.accept(ex, queryMap);
        } catch (Exception e) {
            // todo return 500 or so
        }
    }

    public boolean needsQueryMap() {
        return this.needsQueryMap;
    }
}
