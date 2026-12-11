package de.mel.serve.context;

import com.sun.net.httpserver.HttpExchange;
import de.mel.serve.EndpointHandler;
import de.mel.serve.Handled;
import de.mel.serve.nothandled.NotHandledHandler;
import de.mel.serve.nothandled.NotHandledHandlerBuilder;
import fun.with.interfaces.actions.ActionConsumer;

import java.util.ArrayList;
import java.util.List;

public class ContextHandler {
    private final String path;
    private final EndpointHandler endpointHandler;
    private List<RequestHandler> GEThandlers = new ArrayList<>();
    private List<RequestHandler> POSThandlers = new ArrayList<>();
    private NotHandledHandler notHandledHandler;


    public ContextHandler(String path, EndpointHandler endpointHandler) {
        this.path = path;
        this.endpointHandler = endpointHandler;
    }


    public ContextHandler withNotFoundHandler(ActionConsumer<NotHandledHandlerBuilder> f) {
        NotHandledHandlerBuilder builder = new NotHandledHandlerBuilder();
        f.accept(builder);
        this.notHandledHandler = builder.build();
        return this;
    }

    public RequestHandler withGET() {
        RequestHandler requestHandler = new RequestHandler(this);
        this.GEThandlers.add(requestHandler);
        return requestHandler;
    }

    public String getPath() {
        return this.path;
    }

    public EndpointHandler getEndpointHandler() {
        return endpointHandler;
    }

    public void handleGET(HttpExchange httpExchange) {
        this.handleHandlers(this.GEThandlers, httpExchange);
    }

    public void handlePOST(HttpExchange httpExchange) {
        this.handleHandlers(this.POSThandlers, httpExchange);
    }

    private void handleHandlers(List<RequestHandler> requestHandlers, HttpExchange httpExchange) {
        QueryMap queryMap = null;
        for (RequestHandler requestHandler : requestHandlers) {
            Handled handled = requestHandler.handleExchange(httpExchange, queryMap);
            queryMap = handled.getQueryMap();
            if (handled.wasHandled())
                return;
        }
        if (this.notHandledHandler != null) {
            queryMap = this.notHandledHandler.needsQueryMap() ? queryMap != null ? queryMap : new QueryMap(this.endpointHandler.getPageCache(), httpExchange) : null;
            this.notHandledHandler.handleNotFound(httpExchange, queryMap);
        }

    }


}
