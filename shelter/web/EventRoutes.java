package shelter.web;

import java.util.Map;

import shelter.model.User;
import shelter.service.EventService;

// Event endpoints. Admins create and manage; any logged-in user can
// register themselves; admins can register on behalf of any user.
public class EventRoutes {

    private EventRoutes() {
    }

    public static void register(Router router, EventService events) {
        router.get("/api/events", ctx -> {
            ctx.user();
            ctx.ok(events.listAll());
        });

        router.get("/api/events/{id}", ctx -> {
            ctx.user();
            ctx.ok(events.get(ctx.pathInt("id")));
        });

        router.get("/api/events/{id}/registrations", ctx -> {
            ctx.requireAdmin();
            ctx.ok(events.registrations(ctx.pathInt("id")));
        });

        router.get("/api/events/{id}/recommended-volunteers", ctx -> {
            ctx.requireAdmin();
            ctx.ok(events.recommendedVolunteers(ctx.pathInt("id")));
        });

        router.post("/api/events", ctx -> {
            ctx.requireAdmin();
            ctx.created(events.create(ctx.body()));
        });

        router.put("/api/events/{id}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(events.update(ctx.pathInt("id"), ctx.body()));
        });

        router.delete("/api/events/{id}", ctx -> {
            ctx.requireAdmin();
            events.cancel(ctx.pathInt("id"));
            ctx.ok(Map.of("message", "Event cancelled."));
        });

        router.post("/api/events/{id}/register", ctx -> {
            User user = ctx.user();
            Map<String, Object> body = ctx.body();
            int userId;
            if ("Admin".equals(user.getRole()) && body.get("userId") instanceof Number requestedId) {
                userId = requestedId.intValue();
            } else {
                userId = user.getId();
            }
            ctx.created(events.register(ctx.pathInt("id"), userId));
        });

        router.post("/api/events/{id}/assignments", ctx -> {
            ctx.requireAdmin();
            ctx.created(events.assignVolunteer(ctx.pathInt("id"), ctx.body()));
        });

        router.post("/api/events/{id}/attendance", ctx -> {
            ctx.requireAdmin();
            Map<String, Object> body = ctx.body();
            if (!(body.get("userId") instanceof Number)) {
                throw new IllegalArgumentException("User ID is required.");
            }
            ctx.ok(events.markAttendance(ctx.pathInt("id"), ((Number) body.get("userId")).intValue()));
        });

        router.post("/api/events/{id}/reminder", ctx -> {
            ctx.requireAdmin();
            events.sendReminder(ctx.pathInt("id"));
            ctx.ok(Map.of("message", "Reminders sent to all registered users."));
        });
    }
}
