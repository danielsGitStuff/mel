package de.mel.serve.context.expect;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.context.ContextHandler;
import de.mel.serve.context.QueryMap;
import de.mel.serve.context.RequestHandler;
import fun.with.interfaces.actions.ActionPredicate;

public abstract class RequestExpectation<Input> {
    private final RequestHandler requestHandler;
    protected final ActionPredicate<Input> expectFunction;
    protected boolean needsQueryMap = false;

    public RequestExpectation(RequestHandler requestHandler, ActionPredicate<Input> expectFunction) {
        this.requestHandler = requestHandler;
        this.expectFunction = expectFunction;
        requestHandler.registerExpectation(this);
    }

    public boolean needsQueryMap() {
        return this.needsQueryMap;
    }

    public ContextHandler handle(ActionPredicate<QueryMap> handleConsumer) {
        return this.requestHandler.handle(handleConsumer);
    }

    public abstract boolean canHandle(HttpExchange httpExchange, QueryMap queryMap);
}
