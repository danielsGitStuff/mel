package de.mel.serve.nothandled;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.context.QueryMap;
import fun.with.interfaces.actions.ActionBiConsumer;

public class NotHandledHandlerBuilder {
    public static NotHandledHandlerBuilder start() {
        return new NotHandledHandlerBuilder();
    }

    private final NotHandledHandler handler = new NotHandledHandler();

    public NotHandledHandlerBuilder needsQueryMap() {
        this.handler.needsQueryMap = true;
        return this;
    }

    public NotHandledHandlerBuilder setF(ActionBiConsumer<HttpExchange, QueryMap> f) {
        this.handler.f = f;
        return this;
    }

    public NotHandledHandler build() {
        assert this.handler.f != null;
        return this.handler;
    }
}
