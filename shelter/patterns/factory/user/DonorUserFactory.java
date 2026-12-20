package shelter.patterns.factory.user;

import java.util.List;

import shelter.model.Donor;
import shelter.model.User;

public class DonorUserFactory extends AbstractUserFactory {
    public DonorUserFactory() {
        super();
    }

    @Override
    public String getUserType() {
        return "Donor";
    }

    @Override
    protected User createUserInstance(int id, String name, String email, String phone, List<String> channels) {
        return new Donor(id, name, email, phone, channels);
    }
}
