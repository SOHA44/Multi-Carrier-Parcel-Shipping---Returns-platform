package ReturnsClaims;

import java.util.Set;

public class ClaimTypeHandler extends RequestHandler {

    private final Set<String> allowedTypes = Set.of("Damaged", "Lost", "Delayed", "Other");

    @Override
    public String handle(String trackingNumber, String problemType, String description) {
        if (problemType == null || !allowedTypes.contains(problemType)) {
            return "Invalid claim type!";
        }
        return passToNext(trackingNumber, problemType, description);
    }
}
