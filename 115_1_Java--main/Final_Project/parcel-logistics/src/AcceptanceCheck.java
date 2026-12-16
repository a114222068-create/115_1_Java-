import java.util.ArrayList;

public class AcceptanceCheck {
    private static int passedCount = 0;
    private static int totalCount = 0;

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("   包裹物流與運費管理系統 — 自動驗收測試 (AC)   ");
        System.out.println("==============================================");

        ParcelSystem system = new ParcelSystem();
        DemoScenario.loadSampleData(system);

        // User Story 1: 登記新包裹進站
        OperationResult r1 = system.registerParcel(new NormalParcel("P005", "林佳蓉", 5.0, 10));
        check("AC 1-1 正常登記一般包裹 (運費應為 135 元)",
                r1.isSuccess() && r1.getParcel().calculateShippingFee() == 135.0);

        OperationResult r2 = system.registerParcel(new ExpressParcel("P006", "張志豪", 2.0, true));
        check("AC 1-2 正常登記快捷急件 (運費應為 220 元)",
                r2.isSuccess() && r2.getParcel().calculateShippingFee() == 220.0);

        int countBeforeInvalid = system.getAllParcels().size();
        OperationResult r3Over = system.registerParcel(new NormalParcel("P007", "測試員", 35.0, 10));
        OperationResult r3Dup = system.registerParcel(new NormalParcel("P001", "重複單號", 2.0, 10));
        check("AC 1-3 邊界阻擋：超重 (>30kg) 與重複單號拒收",
                !r3Over.isSuccess() && !r3Dup.isSuccess() && system.getAllParcels().size() == countBeforeInvalid);

        // User Story 2: 查詢包裹明細與方法過載
        Parcel foundById = system.findParcel("P001");
        check("AC 2-1 Overloading 版本1：依單號精準查詢 P001",
                foundById != null && "王小明".equals(foundById.getRecipient()));

        ArrayList<Parcel> foundByName = system.findParcel("王小明", true);
        check("AC 2-2 Overloading 版本2：依收件人查詢多筆包裹 (應為 2 筆)",
                foundByName.size() == 2);

        Parcel notFound = system.findParcel("P999");
        ArrayList<Parcel> notFoundList = system.findParcel("不存在的人", true);
        check("AC 2-3 查無資料時安全回傳空結果不崩潰",
                notFound == null && notFoundList.isEmpty());

        // User Story 3: 辦理包裹簽收與多型營收統計
        OperationResult d1 = system.deliverParcel("P001");
        check("AC 3-1 正常辦理待配送包裹 P001 簽收",
                d1.isSuccess() && "已簽收".equals(d1.getParcel().getStatusText()));

        OperationResult d2 = system.deliverParcel("P001");
        check("AC 3-2 重複簽收已簽收包裹應被阻擋",
                !d2.isSuccess());

        // 驗證多型總運費加總:
        // P001(120) + P002(220) + P003(240) + P004(195) + P005(135) + P006(220) = 1130 元
        double totalRevenue = system.calculateTotalRevenue();
        check("AC 3-3 多型總運費統計加總正確 (應為 1130 元)",
                totalRevenue == 1130.0 && system.countDelivered() == 2);

        System.out.println("==============================================");
        System.out.printf("測試結果總計：%d / %d 通過 (PASS)%n", passedCount, totalCount);
        System.out.println("==============================================");
    }

    private static void check(String label, boolean condition) {
        totalCount++;
        if (condition) {
            passedCount++;
            System.out.println("[PASS] " + label);
        } else {
            System.out.println("[FAIL] " + label);
        }
    }
}
