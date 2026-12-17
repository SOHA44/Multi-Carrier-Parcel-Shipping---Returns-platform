package ReturnsClaims;

public abstract class RequestHandler {

    protected RequestHandler nextHandler;

    public void setNext(RequestHandler nextHandler) {
        this.nextHandler = nextHandler;
    }

    protected String passToNext(String trackingNumber, String requestType, String description) {
        if (nextHandler == null) return null;
        return nextHandler.handle(trackingNumber, requestType, description);
    }

    public abstract String handle(String trackingNumber, String requestType, String description);
}
