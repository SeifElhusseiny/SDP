package shelter.web;

import shelter.service.UserService;
import shelter.model.User;

// User management (admin), volunteer hours/certificates, and the
// self-service profile + notification history of the logged-in user.
public class UserRoutes {

    private UserRoutes() {
    }

    public static void register(Router router, UserService users) {
        router.get("/api/users", ctx -> {
            ctx.requireAdmin();
            String role = ctx.query("role");
            ctx.ok(role.isEmpty() ? users.listAll() : users.listByRole(role));
        });

        router.get("/api/users/{id}", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            if (!"Admin".equals(user.getRole()) && user.getId() != id) {
                throw ApiError.forbidden("You can only view your own account.");
            }
            ctx.ok(users.get(id));
        });

        router.post("/api/users", ctx -> {
            ctx.requireAdmin();
            ctx.created(users.add(ctx.body()));
        });

        router.put("/api/users/{id}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(users.update(ctx.pathInt("id"), ctx.body()));
        });

        router.delete("/api/users/{id}", ctx -> {
            ctx.requireAdmin();
            users.delete(ctx.pathInt("id"));
            ctx.ok(java.util.Map.of("message", "User deleted."));
        });

        router.post("/api/users/{id}/hours", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            if (!"Admin".equals(user.getRole()) && user.getId() != id) {
                throw ApiError.forbidden("You can only log your own volunteer hours.");
            }
            ctx.ok(users.logHours(id, ctx.body()));
        });

        router.get("/api/users/{id}/certificate", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            if (!"Admin".equals(user.getRole()) && user.getId() != id) {
                throw ApiError.forbidden("You can only request your own certificate.");
            }
            java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
            result.put("certificate", users.certificate(id));
            ctx.ok(result);
        });

        // ---------- self service ----------

        router.put("/api/me/profile", ctx -> {
            ctx.ok(users.updateProfile(ctx.user().getId(), ctx.body()));
        });

        router.get("/api/me/notifications", ctx -> {
            ctx.ok(users.notifications(ctx.user().getId()));
        });
    }
}
