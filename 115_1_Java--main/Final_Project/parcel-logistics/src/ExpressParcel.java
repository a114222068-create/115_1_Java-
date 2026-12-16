public class ExpressParcel extends Parcel {
    private boolean sameDay;

    public ExpressParcel(String parcelId, String recipient, double weightKg, boolean sameDay) {
        super(parcelId, recipient, weightKg);
        this.sameDay = sameDay;
    }

    public boolean isSameDay() {
        return sameDay;
    }

    @Override
    public String getParcelType() {
        return sameDay ? "快捷包裹(當日急件)" : "快捷包裹(隔日達)";
    }

    @Override
    public double calculateShippingFee() {
        double baseFee = 120.0;
        double weightFee = getWeight() * 25.0;
        double urgentFee = sameDay ? 50.0 : 0.0;
        return baseFee + weightFee + urgentFee;
    }
}
