import java.util.List;
import java.util.Map;

import shelter.model.AdoptionRequest;
import shelter.model.Adopter;
import shelter.model.Animal;
import shelter.model.SampleData;
import shelter.model.ShelterModel;
import shelter.service.ReportService;

public class AdoptionReportTest {
    public static void main(String[] args) {
        ShelterModel model = ShelterModel.getInstance();
        SampleData.load(model);

        Adopter adopter = (Adopter) model.getUser(4);
        Animal animal = model.getAnimal(1);
        AdoptionRequest completed = new AdoptionRequest(model.nextAdoptionId(), adopter, animal, List.of());
        completed.approve();
        completed.complete();
        model.addAdoption(completed);

        @SuppressWarnings("unchecked")
        Map<String, Object> adoptions = (Map<String, Object>) new ReportService(model)
                .fullReport().get("adoptions");
        if (!Integer.valueOf(1).equals(adoptions.get("approved"))
                || !Integer.valueOf(0).equals(adoptions.get("rejected"))
                || !Double.valueOf(500.0).equals(adoptions.get("feesCollected"))) {
            throw new AssertionError("Completed adoption report is incorrect: " + adoptions);
        }
        System.out.println("Completed adoption report passed.");
    }
}
