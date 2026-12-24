package shelter.web;

import java.util.Map;

import shelter.model.User;
import shelter.service.DonationService;

// Donation endpoints. Admins manage everything; donors may donate for
// themselves and see their own history, receipts and tax statement.
public class DonationRoutes {

    private DonationRoutes() {
    }

    public static void register(Router router, DonationService donations) {
        // The details a payment method needs, so the frontend builds its form.
        router.get("/api/payment-details", ctx -> {
            ctx.user();
            java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
            result.put("details", donations.requiredDetails(ctx.query("method")));
            ctx.ok(result);
        });

        router.get("/api/donations", ctx -> {
            ctx.requireAdmin();
            ctx.ok(donations.listAll());
        });

        router.get("/api/donations/mine", ctx -> {
            User user = ctx.user();
            if (!"Donor".equals(user.getRole())) {
                throw ApiError.forbidden("Only donors have a donation history.");
            }
            ctx.ok(donations.donorHistory(user.getId()));
        });

        router.get("/api/donations/{id}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(donations.get(ctx.pathInt("id")));
        });

        router.post("/api/donations", ctx -> {
            User user = ctx.user();
            Map<String, Object> body = ctx.body();
            int donorId;
            if ("Admin".equals(user.getRole())) {
                if (!(body.get("donorId") instanceof Number requestedId) || requestedId.intValue() <= 0) {
                    throw new IllegalArgumentException("Donor ID is required.");
                }
                donorId = requestedId.intValue();
            } else if ("Donor".equals(user.getRole())) {
                donorId = user.getId();
            } else {
                throw ApiError.forbidden("Only admins and donors can record donations.");
            }
            ctx.created(donations.make(donorId, body));
        });

        router.put("/api/donations/{id}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(donations.update(ctx.pathInt("id"), ctx.body()));
        });

        router.delete("/api/donations/{id}", ctx -> {
            ctx.requireAdmin();
            donations.delete(ctx.pathInt("id"));
            ctx.ok(Map.of("message", "Donation deleted."));
        });

        router.get("/api/donations/{id}/receipt", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            if (!"Admin".equals(user.getRole())) {
                // A donor may only read their own receipt.
                Map<String, Object> donation = donations.get(id);
                Number donorId = (Number) donation.get("donorId");
                if (donorId == null || donorId.intValue() != user.getId()) {
                    throw ApiError.forbidden("That donation does not belong to you.");
                }
            }
            java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
            result.put("receipt", donations.receipt(id));
            ctx.ok(result);
        });

        router.get("/api/donors/{id}/history", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            requireSelfOrAdmin(user, id);
            ctx.ok(donations.donorHistory(id));
        });

        router.get("/api/donors/{id}/tax-statement", ctx -> {
            User user = ctx.user();
            int id = ctx.pathInt("id");
            requireSelfOrAdmin(user, id);
            ctx.ok(donations.taxStatement(id));
        });
    }

    private static void requireSelfOrAdmin(User user, int id) {
        if (!"Admin".equals(user.getRole()) && user.getId() != id) {
            throw ApiError.forbidden("You can only view your own records.");
        }
    }
}
