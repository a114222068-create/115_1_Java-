public class OperationResult {
    private boolean success;
    private String message;
    private Parcel parcel;

    public OperationResult(boolean success, String message, Parcel parcel) {
        this.success = success;
        this.message = message;
        this.parcel = parcel;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Parcel getParcel() {
        return parcel;
    }
}
