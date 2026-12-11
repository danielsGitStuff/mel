package de.mel.serve;

import com.sun.net.httpserver.HttpServer;
import de.mel.auth.tools.N;
import de.mel.serve.context.ContextHandler;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SimpleHttpEndpoint {
    private final Integer httpPort;
    private final ExecutorService executorService;
    private Thread thread;
    private HttpServer server;

    public SimpleHttpEndpoint(Integer httpPort) {
        this.httpPort = httpPort;
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
        this.server = this.startEndpoint();
    }

    protected HttpServer startEndpoint() {
        return N.rte(() -> HttpServer.create(new InetSocketAddress(this.httpPort), 0));
    }

    public void start() {
        this.thread = new Thread(() -> {
            try {
                System.out.println("SimpleHttpEndpoint.start");
                server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
                server.start();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        this.thread.start();
    }

    public void registerContexts(Collection<ContextHandler> contextHandlers) {
        for (ContextHandler contextHandler : contextHandlers) {
            this.server.createContext(contextHandler.getPath(), httpExchange -> contextHandler.getEndpointHandler().onContextCalled(this, httpExchange));
        }
    }
}
