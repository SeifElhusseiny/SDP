package shelter.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.Executors;

import shelter.database.JsonDatabase;
import shelter.model.ShelterModel;
import shelter.patterns.adapter.PetPortalAdapter;
import shelter.patterns.adapter.PetPortalApi;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.patterns.facade.DonationFacade;
import shelter.patterns.observer.DonationCenter;
import shelter.patterns.strategy.NotificationService;
import shelter.patterns.strategy.PaymentProcessor;
import shelter.service.AdoptionService;
import shelter.service.AnimalService;
import shelter.service.CommunicationService;
import shelter.service.DonationService;
import shelter.service.EventService;
import shelter.service.LookupService;
import shelter.service.ReportService;
import shelter.service.UserService;

// The web application: starts the JDK's built-in HTTP server, wires the
// services, registers the REST API routes and serves the built frontend.
public class WebServer {
    private static final int PORT = 8080;
    private static final String STATIC_ROOT = "frontend/dist";
    private static final List<String> ALLOWED_ORIGINS = List.of(
            "http://localhost:5173", "http://127.0.0.1:5173");

    private WebServer() {
    }

    public static void start(ShelterModel model, JsonDatabase database,
            List<AbstractUserFactory> userFactories,
            NotificationService notificationService,
            PaymentProcessor paymentProcessor,
            DonationCenter donationCenter) throws IOException {

        Sessions sessions = new Sessions();
        UserService users = new UserService(model, database, userFactories, notificationService, donationCenter);
        AnimalService animals = new AnimalService(model, database);
        // FACADE: one object that hides the whole donation subsystem, created here and handed in.
        DonationFacade donationFacade = new DonationFacade(model, database, paymentProcessor,
                notificationService, donationCenter);
        DonationService donations = new DonationService(model, database, paymentProcessor, donationFacade);
        EventService events = new EventService(model, database, notificationService);
        AdoptionService adoptions = new AdoptionService(model, database, notificationService);
        LookupService lookups = new LookupService(model, database);
        ReportService reports = new ReportService(model);
        CommunicationService communication = new CommunicationService(model, database,
                notificationService, userFactories, new PetPortalAdapter(new PetPortalApi()));

        Router router = new Router();
        AuthRoutes.register(router, model, database, notificationService, userFactories, sessions, users);
        AnimalRoutes.register(router, animals);
        UserRoutes.register(router, users);
        DonationRoutes.register(router, donations);
        EventRoutes.register(router, events);
        AdoptionRoutes.register(router, adoptions);
        LookupRoutes.register(router, lookups);
        ReportRoutes.register(router, reports);
        CommunicationRoutes.register(router, communication);
        OptionRoutes.register(router, users, animals, donations, adoptions, events, lookups);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        // One worker thread at a time keeps access to the shared model safe
        // (the model is not synchronized, and the load is small).
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.createContext("/api", exchange -> handleApi(exchange, router, sessions));
        server.createContext("/", exchange -> handleStatic(exchange));
        server.start();
        System.out.println("PawKind web server running at http://localhost:" + PORT);
    }

    // ============================== API ==============================

    private static void handleApi(HttpExchange exchange, Router router, Sessions sessions) {
        Ctx ctx = new Ctx(exchange, sessions);
        String method = ctx.method();
        String path = ctx.path();
        try {
            if (method.equals("OPTIONS")) {
                cors(exchange);
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                exchange.getResponseHeaders().set("Access-Control-Max-Age", "86400");
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!router.dispatch(method, path, ctx)) {
                ctx.error(404, "Not found.");
            }
        } catch (ApiError exception) {
            ctx.error(exception.getStatus(), exception.getMessage());
        } catch (IllegalArgumentException exception) {
            ctx.error(400, exception.getMessage());
        } catch (IllegalStateException exception) {
            ctx.error(409, exception.getMessage());
        } catch (Exception exception) {
            System.out.println("Server error on " + method + " " + path + ": " + exception);
            ctx.error(500, "Something went wrong on the server.");
        } finally {
            exchange.close();
        }
    }

    // The React dev server runs on another port during development, so the
    // API must accept requests from it while carrying the session cookie.
    static void cors(HttpExchange exchange) {
        String origin = exchange.getRequestHeaders().getFirst("Origin");
        if (origin != null && ALLOWED_ORIGINS.contains(origin)) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", origin);
            exchange.getResponseHeaders().set("Access-Control-Allow-Credentials", "true");
        }
    }

    // ============================== STATIC FILES ==============================

    // Serves frontend/dist; any unknown path falls back to index.html so the
    // React router can handle it. Without a built frontend a hint is shown.
    private static void handleStatic(HttpExchange exchange) {
        HttpExchange exchangeRef = exchange;
        try {
            String method = exchangeRef.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                notFound(exchangeRef);
                return;
            }
            String path = exchangeRef.getRequestURI().getPath();
            File root = new File(STATIC_ROOT);
            File file = resolveFile(root, path);
            if (file == null) {
                File index = new File(root, "index.html");
                if (index.exists()) {
                    file = index;
                } else {
                    String hint = "<h1>PawKind API server</h1><p>The frontend has not been built yet."
                            + " Run <code>npm run build</code> inside the <code>frontend</code> folder,"
                            + " or use <code>npm run dev</code> there during development.</p>";
                    sendBytes(exchangeRef, 200, "text/html; charset=utf-8",
                            hint.getBytes(StandardCharsets.UTF_8));
                    return;
                }
            }
            sendBytes(exchangeRef, 200, contentType(file.getName()), Files.readAllBytes(file.toPath()));
        } catch (IOException exception) {
            notFound(exchangeRef);
        } finally {
            exchangeRef.close();
        }
    }

    // Resolves a safe path inside the static root (blocks ".."), or null.
    private static File resolveFile(File root, String path) {
        File file = new File(root, path.replaceFirst("^/", ""));
        if (!file.getPath().replace('\\', '/').contains("..") && file.exists() && file.isFile()) {
            return file;
        }
        return null;
    }

    private static void notFound(HttpExchange exchange) {
        sendBytes(exchange, 404, "text/plain; charset=utf-8", "Not found.".getBytes(StandardCharsets.UTF_8));
    }

    private static void sendBytes(HttpExchange exchange, int status, String contentType, byte[] bytes) {
        try {
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        } catch (IOException ignored) {
            // The client went away.
        }
    }

    private static String contentType(String name) {
        String lower = name.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=utf-8";
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) return "text/javascript; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".ico")) return "image/x-icon";
        if (lower.endsWith(".json") || lower.endsWith(".map")) return "application/json";
        if (lower.endsWith(".woff2")) return "font/woff2";
        if (lower.endsWith(".woff")) return "font/woff";
        return "application/octet-stream";
    }
}
