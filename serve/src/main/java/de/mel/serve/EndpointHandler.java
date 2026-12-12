package de.mel.serve;

import com.sun.net.httpserver.HttpExchange;
import de.mel.Lok;
import de.mel.auth.data.access.CertificateManager;
import de.mel.auth.data.access.DatabaseManager;
import de.mel.auth.tools.N;
import de.mel.execute.SqliteExecutor;
import de.mel.serve.cache.PageCache;
import de.mel.serve.cache.PageFileReference;
import de.mel.serve.cache.PageReplacer;
import de.mel.serve.context.ContextHandler;
import de.mel.sql.RWLock;
import de.mel.sql.SQLQueries;
import de.mel.sql.conn.SQLConnector;
import de.mel.sql.transform.SqlResultTransformer;

import java.io.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EndpointHandler implements EndpointListener {

    private PageCache pageCache;

    public PageCache getPageCache() {
        return pageCache;
    }

    public static SQLQueries setupMelAuthSqlqueries(File dir) {
        File dbFile = new File(dir, "db.db");
        return N.rte(() -> {
            SQLQueries sqlQueries = new SQLQueries(SQLConnector.createSqliteConnection(dbFile), true, new RWLock(), SqlResultTransformer.sqliteResultSetTransformer());
            // turn on foreign keys
            sqlQueries.execute("PRAGMA foreign_keys = ON;", null);
            SqliteExecutor sqliteExecutor = new SqliteExecutor(sqlQueries.getSQLConnection());
            if (!sqliteExecutor.checkTablesExist("servicetype", "service", "approval", "certificate")) {
                // find sql file in workingdir
                InputStream resourceAsStream = DatabaseManager.class.getResourceAsStream("/de/mel/auth/sql.sql");
                sqliteExecutor.executeStream(resourceAsStream);
            }
            return sqlQueries;
        });
    }

    private final CertificateManager certificateManager;
    private final SimpleHttpServerSettings simpleHttpServerSettings = new SimpleHttpServerSettings(8777, null);
    private final ExecutorService executorService;
    private SimpleHttpEndpoint httpEndpoint;
    //    private Map<String, ContextHandler> httpPath2contextHandlers = new TreeMap<>();
//    private Map<String, ContextHandler> httpsPath2contextHandlers = new TreeMap<>();
    private Map<SimpleHttpEndpoint, Map<String, ContextHandler>> endpoint2path2contextHandlers = new HashMap<>();

    public EndpointHandler(File dir) {
        dir.mkdirs();
        SQLQueries sqlQueries = EndpointHandler.setupMelAuthSqlqueries(dir);
        certificateManager = N.rte(() -> new CertificateManager(dir, sqlQueries, 4096));
        executorService = Executors.newVirtualThreadPerTaskExecutor();
    }

    protected void configure() {
        this.httpEndpoint = new SimpleHttpEndpoint(8777);
        this.httpEndpoint.startEndpoint();
    }

    public static void main(String[] args) {
        SimpleHttpServerSettings simpleHttpServerSettings = new SimpleHttpServerSettings(8777, null);
        SimpleHttpEndpoint httpEndpoint = new SimpleHttpEndpoint(simpleHttpServerSettings.getPortHttp());
        EndpointHandler endpointHandler = new EndpointHandler(new File("test_dir"));
        endpointHandler.registerPageCache(new PageCache());
        endpointHandler.registerEndpoint(httpEndpoint);
        endpointHandler.createContext("/kese")
                .withNotFoundHandler(b -> b.needsQueryMap()
                        .setF((a, qm) -> System.out.println("EndpointHandler.main " + qm.getMap().getOrDefault("key", "no key supplied"))))
                .withGET()
                .expect((httpExchange, queryMap) -> queryMap.keyEquals("key", "Ja!"))
                .handle(queryMap -> {
                    Lok.info("no 1");
                    queryMap.respondCached()
                            .loadPage(PageFileReference.of("/de/mel/serve/test/error.html"))
                            .withReplacer(PageReplacer.of("replaceMe", (page, qm) -> "replaced"))
                            .withReplacer(PageReplacer.of("replaceMeToo", (page, qm) -> "replacedToo"))
                            .respond();
                    return true;
                })
                .withGET()
                .handle(queryMap -> {
                    Lok.info("no 2");
                    queryMap.respondCached()
                            .respondPage(PageFileReference.of("/de/mel/serve/test/error.html"));
                    return true;
                });
        endpointHandler.start();
        RWLock rwLock = new RWLock();
        System.out.println("EndpointHandler.main.wating...");
        rwLock.lockWrite();
        rwLock.lockWrite();
        System.out.println("EndpointHandler.main.end");
    }

    private EndpointHandler registerPageCache(PageCache pageCache) {
        this.pageCache = pageCache;
        return this;
    }

    private void registerEndpoint(SimpleHttpEndpoint httpEndpoint) {
        this.httpEndpoint = httpEndpoint;
        this.endpoint2path2contextHandlers.put(httpEndpoint, new LinkedHashMap<>());
    }

    public ContextHandler createContext(String path, SimpleHttpEndpoint... endpoints) {
        List<SimpleHttpEndpoint> endpointList = Arrays.asList(endpoints);
        endpointList = endpointList.isEmpty() ? this.endpoint2path2contextHandlers.keySet().stream().toList() : endpointList;
        ContextHandler contextHandler = new ContextHandler(path, this);
        for (SimpleHttpEndpoint endpoint : endpointList) {
            this.endpoint2path2contextHandlers.computeIfAbsent(endpoint, e -> new TreeMap<>())
                    .put(path, contextHandler);
        }
        return contextHandler;
    }

    private void start() {
        List<SimpleHttpEndpoint> endpoints = this.endpoint2path2contextHandlers.keySet().stream().toList();
        for (SimpleHttpEndpoint endpoint : endpoints) {
            Collection<ContextHandler> contextHandlers = this.endpoint2path2contextHandlers.get(endpoint).values();
            endpoint.registerContexts(contextHandlers);
            endpoint.start();
        }
    }

    public void onContextCalled(SimpleHttpEndpoint simpleHttpEndpoint, HttpExchange httpExchange) {
        ContextHandler contextHandler = this.endpoint2path2contextHandlers.getOrDefault(simpleHttpEndpoint, new HashMap<>()).get(httpExchange.getHttpContext().getPath());
        if ("GET".equals(httpExchange.getRequestMethod())) {
            contextHandler.handleGET(httpExchange);
        } else if ("POST".equals(httpExchange.getRequestMethod())) {
            contextHandler.handlePOST(httpExchange);
        } else {
            throw new RuntimeException("Cannot handle request method '" + httpExchange.getRequestMethod() + "'.");
        }
        System.out.println("EndpointHandler.onContextCalled");
    }
}
