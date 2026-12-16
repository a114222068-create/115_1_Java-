import java.util.ArrayList;

public class ParcelSystem {
    private ArrayList<Parcel> parcels;

    public ParcelSystem() {
        this.parcels = new ArrayList<>();
    }

    // 註冊新包裹（含重量與單號防呆驗證）
    public OperationResult registerParcel(Parcel parcel) {
        if (parcel == null) {
            return new OperationResult(false, "錯誤：包裹資料不可為空。", null);
        }
        if (parcel.getParcelId() == null || parcel.getParcelId().trim().isEmpty()) {
            return new OperationResult(false, "錯誤：包裹單號不可為空白。", null);
        }
        if (parcel.getRecipient() == null || parcel.getRecipient().trim().isEmpty()) {
            return new OperationResult(false, "錯誤：收件人姓名不可為空白。", null);
        }
        if (parcel.getWeight() <= 0) {
            return new OperationResult(false, "錯誤：包裹重量必須大於 0 公斤。", parcel);
        }
        if (parcel.isOverweight()) {
            return new OperationResult(false,
                    String.format("錯誤：包裹超重 (%.1f kg > %.1f kg 上限)，系統拒收。",
                            parcel.getWeight(), Parcel.MAX_WEIGHT_KG), parcel);
        }
        if (findParcel(parcel.getParcelId()) != null) {
            return new OperationResult(false,
                    "錯誤：單號 [" + parcel.getParcelId() + "] 已存在，請勿重複登錄。", parcel);
        }

        parcels.add(parcel);
        return new OperationResult(true,
                String.format("登記成功！%s | 應收運費：%.0f 元",
                        parcel.getParcelId(), parcel.calculateShippingFee()), parcel);
    }

    // 方法過載 (Overloading) 1：依包裹單號精準查詢
    public Parcel findParcel(String parcelId) {
        if (parcelId == null) {
            return null;
        }
        for (Parcel p : parcels) {
            if (p.getParcelId().equalsIgnoreCase(parcelId.trim())) {
                return p;
            }
        }
        return null;
    }

    // 方法過載 (Overloading) 2：依收件人姓名關鍵字查詢多筆包裹
    public ArrayList<Parcel> findParcel(String recipientKeyword, boolean byRecipient) {
        ArrayList<Parcel> matched = new ArrayList<>();
        if (recipientKeyword == null || recipientKeyword.trim().isEmpty()) {
            return matched;
        }
        String keyword = recipientKeyword.trim().toLowerCase();
        for (Parcel p : parcels) {
            if (p.getRecipient().toLowerCase().contains(keyword)) {
                matched.add(p);
            }
        }
        return matched;
    }

    // 辦理包裹簽收
    public OperationResult deliverParcel(String parcelId) {
        Parcel target = findParcel(parcelId);
        if (target == null) {
            return new OperationResult(false, "錯誤：找不到單號 [" + parcelId + "] 的包裹。", null);
        }
        if (target.isDelivered()) {
            return new OperationResult(false,
                    "錯誤：包裹 [" + target.getParcelId() + "] 已完成簽收，請勿重複操作。", target);
        }
        target.markDelivered();
        return new OperationResult(true,
                "簽收成功！包裹 [" + target.getParcelId() + "] 狀態已更新為「已簽收」。", target);
    }

    // 取得所有包裹清單
    public ArrayList<Parcel> getAllParcels() {
        return new ArrayList<>(parcels);
    }

    // 多型計算總運費營收
    public double calculateTotalRevenue() {
        double total = 0.0;
        for (Parcel p : parcels) {
            total += p.calculateShippingFee();
        }
        return total;
    }

    // 計算已簽收包裹數量
    public int countDelivered() {
        int count = 0;
        for (Parcel p : parcels) {
            if (p.isDelivered()) {
                count++;
            }
        }
        return count;
    }
}
