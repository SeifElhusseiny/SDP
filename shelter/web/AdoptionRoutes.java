package shelter.web;

import java.util.Map;

import shelter.model.User;
import shelter.service.AdoptionService;

// Adoption endpoints: DECORATOR package preview, requests by adopters,
// and approve/reject/complete (STATE) and delete by admins.
public class AdoptionRoutes {

    private AdoptionRoutes() {
    }

    public static void register(Router router, AdoptionService adoptions) {
        router.get("/api/adoptions", ctx -> {
            ctx.requireAdmin();
            ctx.ok(adoptions.listAll());
        });

        router.get("/api/adoptions/mine", ctx -> {
            User user = ctx.user();
            if (!"Adopter".equals(user.getRole())) {
                throw ApiError.forbidden("Only adopters have adoption requests.");
            }
            ctx.ok(adoptions.listByAdopter(user.getId()));
        });

        router.get("/api/adoptions/{id}", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            Map<String, Object> request = adoptions.get(id);
            if (!"Admin".equals(user.getRole())) {
                Number adopterId = (Number) request.get("adopterId");
                if (adopterId == null || adopterId.intValue() != user.getId()) {
                    throw ApiError.forbidden("That request does not belong to you.");
                }
            }
            ctx.ok(request);
        });

        router.post("/api/adoptions/package-preview", ctx -> {
            ctx.user();
            ctx.ok(adoptions.packagePreview(shelter.database.ModelMaps.textList(ctx.body(), "addOns")));
        });

        router.post("/api/adoptions", ctx -> {
            User user = ctx.user();
            Map<String, Object> body = ctx.body();
            int adopterId;
            if ("Admin".equals(user.getRole()) && body.get("adopterId") instanceof Number requestedId) {
                adopterId = requestedId.intValue();
            } else if ("Adopter".equals(user.getRole())) {
                adopterId = user.getId();
            } else {
                throw ApiError.forbidden("Only adopters can submit adoption requests.");
            }
            ctx.created(adoptions.create(adopterId, body));
        });

        router.post("/api/adoptions/{id}/approve", ctx -> {
            ctx.requireAdmin();
            ctx.ok(adoptions.approve(ctx.pathInt("id")));
        });

        router.post("/api/adoptions/{id}/reject", ctx -> {
            ctx.requireAdmin();
            ctx.ok(adoptions.reject(ctx.pathInt("id")));
        });

        router.post("/api/adoptions/{id}/complete", ctx -> {
            ctx.requireAdmin();
            ctx.ok(adoptions.complete(ctx.pathInt("id")));
        });

        router.delete("/api/adoptions/{id}", ctx -> {
            ctx.requireAdmin();
            adoptions.delete(ctx.pathInt("id"));
            ctx.ok(Map.of("message", "Request deleted."));
        });
    }
}
