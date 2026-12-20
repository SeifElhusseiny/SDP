package shelter.patterns.factory.user;

import java.util.List;

import shelter.model.Adopter;
import shelter.model.User;

public class AdopterUserFactory extends AbstractUserFactory {
    public AdopterUserFactory() {
        super();
    }

    @Override
    public String getUserType() {
        return "Adopter";
    }

    @Override
    protected User createUserInstance(int id, String name, String email, String phone, List<String> channels) {
        return new Adopter(id, name, email, phone, channels);
    }
}
