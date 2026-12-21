package shelter.web;

import shelter.service.AnimalService;

// Animal endpoints. Browsing available animals is public (it powers the
// landing page); every other action needs a session, and changes are
// admin-only except recording care, which volunteers may do too.
public class AnimalRoutes {

    private AnimalRoutes() {
    }

    public static void register(Router router, AnimalService animals) {
        router.get("/api/animals", ctx -> {
            ctx.user();
            ctx.ok(animals.listAll());
        });

        router.get("/api/animals/available", ctx -> ctx.ok(animals.listAvailable()));

        router.get("/api/animals/{id}", ctx -> {
            ctx.user();
            ctx.ok(animals.get(ctx.pathInt("id")));
        });

        router.post("/api/animals", ctx -> {
            ctx.requireAdmin();
            ctx.created(animals.add(ctx.body()));
        });

        router.put("/api/animals/{id}", ctx -> {
            shelter.model.User user = ctx.user();
            try {
                ctx.ok(animals.update(ctx.pathInt("id"), ctx.body(), user));
            } catch (SecurityException exception) {
                throw ApiError.forbidden(exception.getMessage());
            }
        });

        router.delete("/api/animals/{id}", ctx -> {
            ctx.requireAdmin();
            animals.delete(ctx.pathInt("id"));
            ctx.ok(java.util.Map.of("message", "Animal deleted."));
        });

        router.post("/api/animals/{id}/care", ctx -> {
            shelter.model.User user = ctx.user();
            if (!"Admin".equals(user.getRole()) && !"Volunteer".equals(user.getRole())) {
                throw ApiError.forbidden("Only admins and volunteers can record care.");
            }
            ctx.ok(animals.recordCare(ctx.pathInt("id"), ctx.body()));
        });

        router.post("/api/animals/{id}/care-routine", ctx -> {
            shelter.model.User user = ctx.user();
            if (!"Admin".equals(user.getRole()) && !"Volunteer".equals(user.getRole())) {
                throw ApiError.forbidden("Only admins and volunteers can run a care routine.");
            }
            ctx.ok(animals.runCareRoutine(ctx.pathInt("id")));
        });

        router.get("/api/animals/{id}/care", ctx -> {
            ctx.user();
            ctx.ok(animals.careHistory(ctx.pathInt("id")));
        });
    }
}
