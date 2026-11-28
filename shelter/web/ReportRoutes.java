package shelter.web;

import shelter.service.ReportService;

// The shelter impact report (admin only).
public class ReportRoutes {

    private ReportRoutes() {
    }

    public static void register(Router router, ReportService reports) {
        router.get("/api/reports", ctx -> {
            ctx.requireAdmin();
            ctx.ok(reports.fullReport());
        });
    }
}
