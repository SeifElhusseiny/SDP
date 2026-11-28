package shelter.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Very small router for the REST API. Routes are registered as
// "METHOD /path/{param}" and matched segment by segment, so
// "/api/animals/{id}" matches "/api/animals/5" with pathParam id = 5.
public class Router {

    @FunctionalInterface
    public interface Handler {
        void handle(Ctx ctx) throws Exception;
    }

    private static class Route {
        final String method;
        final String[] segments;
        final int literalSegments;
        final Handler handler;

        Route(String method, String pattern, Handler handler) {
            this.method = method;
            this.segments = pattern.split("/");
            int literals = 0;
            for (String segment : this.segments) {
                if (!segment.startsWith("{")) {
                    literals++;
                }
            }
            this.literalSegments = literals;
            this.handler = handler;
        }

        int specificity() {
            return literalSegments;
        }
    }

    private final List<Route> routes = new ArrayList<>();

    public void get(String pattern, Handler handler) {
        add("GET", pattern, handler);
    }

    public void post(String pattern, Handler handler) {
        add("POST", pattern, handler);
    }

    public void put(String pattern, Handler handler) {
        add("PUT", pattern, handler);
    }

    public void delete(String pattern, Handler handler) {
        add("DELETE", pattern, handler);
    }

    private void add(String method, String pattern, Handler handler) {
        routes.add(new Route(method, pattern, handler));
    }

    public boolean dispatch(String method, String path, Ctx ctx) throws Exception {
        Route best = null;
        Map<String, String> bestParams = null;
        for (Route route : routes) {
            if (!route.method.equals(method)) {
                continue;
            }
            Map<String, String> params = match(route, path);
            if (params != null && (best == null || route.specificity() >= best.specificity())) {
                best = route;
                bestParams = params;
            }
        }
        if (best == null) {
            return false;
        }
        bestParams.forEach(ctx::pathParam);
        best.handler.handle(ctx);
        return true;
    }

    // Returns the path parameters, or null when the route does not match.
    private Map<String, String> match(Route route, String path) {
        String[] parts = path.split("/");
        if (parts.length != route.segments.length) {
            return null;
        }
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < parts.length; i++) {
            String patternSegment = route.segments[i];
            if (patternSegment.startsWith("{") && patternSegment.endsWith("}")) {
                params.put(patternSegment.substring(1, patternSegment.length() - 1), parts[i]);
            } else if (!patternSegment.equals(parts[i])) {
                return null;
            }
        }
        return params;
    }
}
