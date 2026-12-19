package shelter.patterns.template;

public class DogCareProcess extends AnimalCareProcess {

    @Override
    protected String careTip(String item) {
        switch (item) {
            case "Food": return "dogs should get a walk about an hour after eating.";
            case "Grooming": return "check the ears and paws for ticks while grooming.";
            case "Vaccine": return "keep the dog away from other dogs for 48 hours.";
            default: return "log the dog's energy and appetite over the next few days.";
        }
    }
}
