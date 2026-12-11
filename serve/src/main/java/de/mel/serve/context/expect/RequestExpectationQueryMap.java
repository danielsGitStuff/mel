package de.mel.serve.context.expect;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.context.QueryMap;
import de.mel.serve.context.RequestHandler;
import fun.with.interfaces.actions.ActionPredicate;

public class RequestExpectationQueryMap extends RequestExpectation<QueryMap> {
    public RequestExpectationQueryMap(RequestHandler requestHandler, ActionPredicate<QueryMap> expectFunction) {
        super(requestHandler, expectFunction);
        this.needsQueryMap = true;
    }

    @Override
    public boolean canHandle(HttpExchange httpExchange, QueryMap queryMap) {
        return this.expectFunction.test(queryMap);
    }
}
