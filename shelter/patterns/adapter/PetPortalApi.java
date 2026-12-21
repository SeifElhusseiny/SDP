package shelter.patterns.adapter;

import java.util.Arrays;

public class PetPortalApi {
    public void uploadListing(String title, String description, String[] tags) {
        System.out.println("[PetPortal] " + title + " | " + description + " | Tags: " + Arrays.toString(tags));
    }
}
