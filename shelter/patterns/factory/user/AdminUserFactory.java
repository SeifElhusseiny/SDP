package shelter.patterns.factory.user;

import java.util.List;

import shelter.model.Admin;
import shelter.model.User;

public class AdminUserFactory extends AbstractUserFactory {
    public AdminUserFactory() {
        super();
    }

    @Override
    public String getUserType() {
        return "Admin";
    }

    @Override
    protected User createUserInstance(int id, String name, String email, String phone, List<String> channels) {
        return new Admin(id, name, email, phone, channels);
    }
}
