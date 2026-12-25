package shelter.patterns.factory.user;

import java.util.List;

import shelter.model.User;

public abstract class AbstractUserFactory {
    public AbstractUserFactory() {
    }

    public abstract String getUserType();

    public final User createUser(int id, String name, String email, String phone, List<String> channels) {
        return createUser(id, name, email, phone, channels, null);
    }

    public final User createUser(int id, String name, String email, String phone, List<String> channels,
            String passwordHash) {
        User user = createUserInstance(id, name, email, phone, channels);
        if (passwordHash != null) {
            user.setPasswordHash(passwordHash);
        }
        return user;
    }

    protected abstract User createUserInstance(int id, String name, String email, String phone,
            List<String> channels);

    @Override
    public final String toString() {
        return getUserType();
    }
}
