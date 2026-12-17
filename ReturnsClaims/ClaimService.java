package ReturnsClaims;

public class ClaimService extends Request {

    private final String problemType;
    private final String description;

    public ClaimService(int claimId, String trackingNumber, int userId,
                        String customerEmail, String problemType,
                        String description, String status) {
        super(claimId, trackingNumber, userId, customerEmail, status);
        this.problemType = problemType;
        this.description = description;
    }

    public ClaimService(String trackingNumber, int userId,
                        String customerEmail, String problemType,
                        String description) {
        super(trackingNumber, userId, customerEmail);
        this.problemType = problemType;
        this.description = description;
    }

    // Backward-compatible constructors
    public ClaimService(int claimId, String trackingNumber, int userId,
                        String problemType, String description, String status) {
        this(claimId, trackingNumber, userId, null,
                problemType, description, status);
    }

    public ClaimService(String trackingNumber, int userId,
                        String problemType, String description) {
        this(trackingNumber, userId, null, problemType, description);
    }

    public int getClaimId() {
        return getId();
    }

    public String getProblemType() {
        return problemType;
    }

    public String getDescription() {
        return description;
    }
}
