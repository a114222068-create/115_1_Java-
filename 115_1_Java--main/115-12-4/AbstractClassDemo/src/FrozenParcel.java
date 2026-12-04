public class FrozenParcel extends Parcel {

    private int extraFee;

    public FrozenParcel(String name, int weight, int extraFee) {
        super(name, weight);
        this.extraFee = extraFee;
    }

    @Override
    protected int ratePerKg() {
        return 50;
    }

    @Override
    public int fee() {
        return super.fee() + extraFee;
    }
}
