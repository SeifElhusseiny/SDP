package shelter.web;

import java.util.Map;

import shelter.service.LookupService;

// Lookup table endpoints. All logged-in users can read; only admins edit.
// The {index} path parameter is 0-based.
public class LookupRoutes {

    private LookupRoutes() {
    }

    public static void register(Router router, LookupService lookups) {
        router.get("/api/lookups", ctx -> {
            ctx.user();
            ctx.ok(lookups.listAll());
        });

        // COMMAND pattern: undo/redo of lookup edits (admins only).
        router.get("/api/lookups/history", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.historyState());
        });

        router.post("/api/lookups/undo", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.undo());
        });

        router.post("/api/lookups/redo", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.redo());
        });

        router.get("/api/lookups/{table}", ctx -> {
            ctx.user();
            ctx.ok(lookups.listValues(ctx.path("table")));
        });

        router.post("/api/lookups/{table}/values", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.addValue(ctx.path("table"), ctx.body()));
        });

        router.put("/api/lookups/{table}/values/{index}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.updateValue(ctx.path("table"), intParam(ctx, "index"), ctx.body()));
        });

        router.delete("/api/lookups/{table}/values/{index}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(lookups.deleteValue(ctx.path("table"), intParam(ctx, "index")));
        });
    }

    private static int intParam(Ctx ctx, String name) {
        try {
            return Integer.parseInt(ctx.path(name));
        } catch (NumberFormatException exception) {
            throw ApiError.notFound("Not found.");
        }
    }
}
