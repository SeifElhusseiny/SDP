package shelter.web;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import shelter.service.AdoptionService;
import shelter.service.AnimalService;
import shelter.service.DonationService;
import shelter.service.EventService;
import shelter.service.LookupService;
import shelter.service.UserService;

// One endpoint that returns every option the frontend forms need: the
// factory-provided lists (channels, payment methods, add-ons, roles) and
// the lookup tables and constants.
public class OptionRoutes {

    private OptionRoutes() {
    }

    public static void register(Router router, UserService users, AnimalService animals,
            DonationService donations, AdoptionService adoptions, EventService events,
            LookupService lookups) {
        router.get("/api/options", ctx -> {
            ctx.user();
            Map<String, Object> options = new LinkedHashMap<>();
            options.put("channels", users.supportedChannels());
            options.put("roles", users.supportedRoles());
            options.put("homeTypes", Arrays.asList(UserService.HOME_TYPES));
            options.put("paymentMethods", donations.supportedPaymentMethods());
            options.put("adoptionAddOns", adoptions.supportedAddOns());
            options.put("skills", events.supportedSkills());
            options.put("animalStatuses", Arrays.asList(shelter.model.Animal.STATUSES));
            options.put("animalHealth", Arrays.asList(shelter.model.Animal.HEALTH));
            options.put("lookups", lookups.listAll());
            ctx.ok(options);
        });
    }
}
