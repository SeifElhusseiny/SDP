package shelter.patterns.state;

// Turns a saved status name back into its state object when the
// JSON database is loaded.
public final class AdoptionStates {

    private AdoptionStates() {
    }

    public static AdoptionState fromName(String name) {
        if (name == null) {
            return new PendingState();
        }
        switch (name) {
            case "Approved":
                return new ApprovedState();
            case "Rejected":
                return new RejectedState();
            case "Pending":
                return new PendingState();
            default:
                throw new IllegalArgumentException("Unknown adoption status: " + name);
        }
    }
}
