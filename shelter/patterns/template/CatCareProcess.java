package shelter.patterns.template;

public class CatCareProcess extends AnimalCareProcess {

    @Override
    protected String careTip(String item) {
        switch (item) {
            case "Food": return "make sure fresh water is next to the food bowl.";
            case "Grooming": return "brush gently and check for hairballs.";
            case "Medicine": return "hide tablets in a small treat; cats often refuse them.";
            default: return "watch the litter box for any change over the next few days.";
        }
    }
}
