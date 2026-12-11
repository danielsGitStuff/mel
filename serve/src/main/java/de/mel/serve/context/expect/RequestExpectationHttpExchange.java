package de.mel.serve.context.expect;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.context.QueryMap;
import de.mel.serve.context.RequestHandler;
import fun.with.interfaces.actions.ActionPredicate;

public class RequestExpectationHttpExchange extends RequestExpectation<HttpExchange> {
    public RequestExpectationHttpExchange(RequestHandler requestHandler, ActionPredicate<HttpExchange> expectFunction) {
        super(requestHandler, expectFunction);
    }

    @Override
    public boolean canHandle(HttpExchange httpExchange, QueryMap queryMap) {
        return this.expectFunction.test(httpExchange);
    }
}
