package shelter.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import shelter.database.JsonDatabase;
import shelter.database.ModelMaps;
import shelter.model.ShelterModel;
import shelter.model.User;
import shelter.patterns.factory.strategy.AbstractNotificationFactory;
import shelter.patterns.factory.user.AbstractUserFactory;
import shelter.service.AuthenticationService;
import shelter.service.UserService;

// Authentication endpoints: login, signup, logout and the current user.
public class AuthRoutes {

    private AuthRoutes() {
    }

    public static void register(Router router, ShelterModel model, JsonDatabase database,
            List<AbstractNotificationFactory> notificationFactories,
            List<AbstractUserFactory> userFactories,
            Sessions sessions, UserService users) {
        AuthenticationService auth = new AuthenticationService(model, notificationFactories);

        router.post("/api/auth/login", ctx -> {
            Map<String, Object> body = ctx.body();
            String email = ModelMaps.text(body, "email").trim();
            String password = ModelMaps.text(body, "password");
            String role = ModelMaps.text(body, "role").trim();
            if (email.isEmpty() || password.isEmpty()) {
                throw new ApiError(400, "Email and password are required.");
            }
            try {
                User user = auth.login(email, password.toCharArray(), role);
                ctx.cookieValue(Sessions.COOKIE_NAME, sessions.create(user), 60 * 60 * 24 * 7);
                Map<String, Object> response = ModelMaps.userToPublicMap(user);
                response.putAll(auth.loginMetadata(user));
                ctx.ok(response);
            } catch (IllegalArgumentException exception) {
                // Wrong credentials or role mismatch must answer 401, not 400.
                throw ApiError.unauthorized(exception.getMessage());
            }
        });

        router.post("/api/auth/signup", ctx -> {
            Map<String, Object> body = ctx.body();
            String role = ModelMaps.text(body, "role").trim();
            AbstractUserFactory userFactory = null;
            for (AbstractUserFactory candidate : userFactories) {
                if (candidate.getUserType().equals(role)) {
                    userFactory = candidate;
                }
            }
            User user = auth.signup(userFactory, ModelMaps.text(body, "name").trim(),
                    ModelMaps.text(body, "email").trim(), ModelMaps.text(body, "phone").trim(),
                    ModelMaps.textList(body, "channels"), ModelMaps.text(body, "password").toCharArray());
            database.save(model);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("user", ModelMaps.userToPublicMap(user));
            result.put("message", "Account created. You can log in now.");
            ctx.created(result);
        });

        router.post("/api/auth/logout", ctx -> {
            sessions.remove(ctx.cookie(Sessions.COOKIE_NAME));
            // Expire the cookie in the browser as well.
            ctx.cookieValue(Sessions.COOKIE_NAME, "", 0);
            ctx.ok(Map.of("message", "Logged out."));
        });

        router.get("/api/auth/me", ctx -> {
            User user = ctx.userOrNull();
            if (user == null) {
                throw ApiError.unauthorized("Please log in.");
            }
            Map<String, Object> response = ModelMaps.userToPublicMap(user);
            response.putAll(auth.loginMetadata(user));
            ctx.ok(response);
        });

        // Kept for reference by the options endpoint: the roles the UI may show.
        users.supportedRoles();
    }
}
