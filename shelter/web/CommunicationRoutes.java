package shelter.web;

import shelter.service.CommunicationService;

// Admin communication tools: direct messages, role and channel broadcasts,
// and social-media posts.
public class CommunicationRoutes {

    private CommunicationRoutes() {
    }

    public static void register(Router router, CommunicationService communication) {
        router.post("/api/communication/users/{userId}", ctx -> {
            ctx.requireAdmin();
            ctx.ok(communication.messageUser(ctx.pathInt("userId"), ctx.body()));
        });

        router.post("/api/communication/roles", ctx -> {
            ctx.requireAdmin();
            ctx.ok(communication.messageRole(ctx.body()));
        });

        router.post("/api/communication/channels", ctx -> {
            ctx.requireAdmin();
            ctx.ok(communication.messageChannel(ctx.body()));
        });

        router.post("/api/communication/posts", ctx -> {
            ctx.requireAdmin();
            ctx.created(communication.publishPost(ctx.body()));
        });

        router.post("/api/communication/available-animals", ctx -> {
            ctx.requireAdmin();
            ctx.ok(communication.postAvailableAnimals());
        });
    }
}
