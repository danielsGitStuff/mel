package de.mel.serve.context;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.Handled;
import de.mel.serve.context.expect.RequestExpectation;
import de.mel.serve.context.expect.RequestExpectationHttpExchange;
import de.mel.serve.context.expect.RequestExpectationQueryMap;
import fun.with.interfaces.actions.ActionBiPredicate;
import fun.with.interfaces.actions.ActionPredicate;

import java.util.ArrayList;
import java.util.List;

public class RequestHandler {
    private final ContextHandler contextHandler;
    private boolean isGeneralHandler = true;
    private List<RequestExpectation<?>> expectations = new ArrayList<>();
    private ActionPredicate<QueryMap> handleConsumer;

    public RequestHandler(ContextHandler contextHandler) {
        this.contextHandler = contextHandler;
    }

    public ContextHandler getContextHandler() {
        return contextHandler;
    }

    public RequestExpectation<?> expect(ActionPredicate<HttpExchange> expectFunction) {
        this.isGeneralHandler = false;
        return new RequestExpectationHttpExchange(this, expectFunction);
    }

    public RequestExpectation<?> expect(ActionBiPredicate<HttpExchange, QueryMap> expectFunction) {
        return new RequestExpectationQueryMap(this, queryMap -> expectFunction.performAction(queryMap.getHttpExchange(), queryMap));
    }

//    public RequestExpectation expect(String key, String expectedValue) {
//        return this.expect(key, s -> Objects.equals(s, expectedValue));
//    }

//    public RequestExpectation expect(String key, ActionFunction<String, Boolean> expectFunction) {
//        this.isGeneralHandler = false;
//        return new RequestExpectation(this, key, expectFunction);
//    }

    public void registerExpectation(RequestExpectation<?> requestExpectation) {
        this.isGeneralHandler = false;
        this.expectations.add(requestExpectation);
    }

    public ContextHandler handle(ActionPredicate<QueryMap> handleConsumer) {
        this.handleConsumer = queryMap -> {
            handleConsumer.test(queryMap);
            return true;
        };
        return this.contextHandler;
    }

    private Handled handleException(HttpExchange httpExchange, Handled handled) {
        // todo exception handling here
        System.err.println("Got exception: " + handled.getException().getClass().getSimpleName());
        return handled.setWasHandled(true);
    }

    public Handled handleExchange(HttpExchange httpExchange, QueryMap queryMap) {
        final Handled handled = new Handled();
        boolean canHandle = true;
        boolean wasSuccessful = false;
        for (RequestExpectation<?> expectation : this.expectations) {
            queryMap = (expectation.needsQueryMap() && queryMap == null) ? new QueryMap(this.contextHandler.getEndpointHandler().getPageCache() ,httpExchange) : queryMap;
            handled.setQueryMap(queryMap);
            try {
                canHandle = expectation.canHandle(httpExchange, queryMap);
            } catch (Exception e) {
                return this.handleException(httpExchange, handled.setException(e));
            }
            if (!canHandle)
                break;
        }
        handled.setWasHandled(canHandle);
        if (canHandle) {
            queryMap = queryMap == null ? new QueryMap(this.contextHandler.getEndpointHandler().getPageCache(), httpExchange) : queryMap;
            try {
                handled.setWasSuccessful(wasSuccessful);
                return handled.setWasSuccessful(this.handleConsumer.test(queryMap));
            } catch (Exception e) {
                return this.handleException(httpExchange, handled.setException(e));
            }
        }
        return handled;
    }
}
