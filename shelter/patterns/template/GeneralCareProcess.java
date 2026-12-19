package shelter.patterns.template;

// Rabbits, birds and any other species.
public class GeneralCareProcess extends AnimalCareProcess {

    @Override
    protected String careTip(String item) {
        return "note how the animal reacts so the next volunteer knows.";
    }
}
