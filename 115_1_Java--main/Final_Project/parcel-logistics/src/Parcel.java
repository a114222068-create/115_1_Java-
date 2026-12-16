public abstract class Parcel implements Weighable {
    public static final double MAX_WEIGHT_KG = 30.0;

    private String parcelId;
    private String recipient;
    private double weightKg;
    private boolean delivered;

    public Parcel(String parcelId, String recipient, double weightKg) {
        this.parcelId = parcelId;
        this.recipient = recipient;
        this.weightKg = weightKg;
        this.delivered = false;
    }

    public String getParcelId() {
        return parcelId;
    }

    public String getRecipient() {
        return recipient;
    }

    @Override
    public double getWeight() {
        return weightKg;
    }

    @Override
    public boolean isOverweight() {
        return weightKg > MAX_WEIGHT_KG;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public void markDelivered() {
        this.delivered = true;
    }

    public String getStatusText() {
        return delivered ? "已簽收" : "待配送";
    }

    public abstract String getParcelType();

    public abstract double calculateShippingFee();

    public String getSummary() {
        return String.format("[%s] %s | 收件人: %s | 重量: %.1f kg | 運費: %.0f 元 | 狀態: %s",
                parcelId, getParcelType(), recipient, weightKg, calculateShippingFee(), getStatusText());
    }
}
