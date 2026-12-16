public class NormalParcel extends Parcel {
    private int distanceKm;

    public NormalParcel(String parcelId, String recipient, double weightKg, int distanceKm) {
        super(parcelId, recipient, weightKg);
        this.distanceKm = distanceKm;
    }

    public int getDistanceKm() {
        return distanceKm;
    }

    @Override
    public String getParcelType() {
        return "一般包裹";
    }

    @Override
    public double calculateShippingFee() {
        double baseFee = 60.0;
        double weightFee = getWeight() * 15.0;
        double distanceFee = (distanceKm > 50) ? 30.0 : 0.0;
        return baseFee + weightFee + distanceFee;
    }
}
