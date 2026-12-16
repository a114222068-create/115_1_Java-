import java.util.ArrayList;
import java.util.Scanner;

public class DemoScenario {
    public static void loadSampleData(ParcelSystem system) {
        system.registerParcel(new NormalParcel("P001", "王小明", 4.0, 20));
        system.registerParcel(new ExpressParcel("P002", "李小華", 2.0, true));
        system.registerParcel(new NormalParcel("P003", "陳大文", 10.0, 80));
        system.registerParcel(new ExpressParcel("P004", "王小明", 3.0, false));
        // 預設將 P003 設為已簽收，方便展示重複簽收防呆與狀態統計
        system.deliverParcel("P003");
    }

    public static void main(String[] args) {
        ParcelSystem system = new ParcelSystem();
        loadSampleData(system);
        Scanner scanner = new Scanner(System.in);

        System.out.println("==========================================");
        System.out.println("   包裹物流與運費管理系統 (Parcel System)   ");
        System.out.println("   已自動載入 4 筆預設資料供測試使用        ");
        System.out.println("==========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n請選擇功能：");
            System.out.println("1. 檢視所有包裹與站點營收統計");
            System.out.println("2. 登記新包裹進站");
            System.out.println("3. 查詢包裹（依單號 / 收件人）");
            System.out.println("4. 辦理包裹簽收");
            System.out.println("0. 離開系統");
            System.out.print("請輸入選項: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printAllParcelsAndStats(system);
                    break;
                case "2":
                    handleRegister(system, scanner);
                    break;
                case "3":
                    handleSearch(system, scanner);
                    break;
                case "4":
                    handleDeliver(system, scanner);
                    break;
                case "0":
                    running = false;
                    System.out.println("系統已結束，謝謝使用！");
                    break;
                default:
                    System.out.println("無效選項，請輸入 0 到 4 之間的數字。");
            }
        }
        scanner.close();
    }

    private static void printAllParcelsAndStats(ParcelSystem system) {
        ArrayList<Parcel> list = system.getAllParcels();
        System.out.println("\n--- 目前站內包裹清單 ---");
        for (Parcel p : list) {
            System.out.println(p.getSummary());
        }
        int total = list.size();
        int delivered = system.countDelivered();
        int pending = total - delivered;
        System.out.println("------------------------");
        System.out.printf("總件數: %d 件 | 待配送: %d 件 | 已簽收: %d 件 | 總運費營收: %.0f 元%n",
                total, pending, delivered, system.calculateTotalRevenue());
    }

    private static void handleRegister(ParcelSystem system, Scanner scanner) {
        System.out.print("請選擇包裹類型 (1: 一般包裹, 2: 快捷包裹): ");
        String type = scanner.nextLine().trim();
        System.out.print("請輸入包裹單號 (例如 P005): ");
        String id = scanner.nextLine().trim();
        System.out.print("請輸入收件人姓名: ");
        String recipient = scanner.nextLine().trim();

        double weight;
        try {
            System.out.print("請輸入包裹重量 (kg, 上限 30kg): ");
            weight = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("錯誤：重量必須為數字！");
            return;
        }

        Parcel newParcel;
        if ("1".equals(type)) {
            int distance;
            try {
                System.out.print("請輸入配送距離 (km): ");
                distance = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("錯誤：距離必須為整數！");
                return;
            }
            newParcel = new NormalParcel(id, recipient, weight, distance);
        } else if ("2".equals(type)) {
            System.out.print("是否為當日急件？(y/n): ");
            boolean sameDay = "y".equalsIgnoreCase(scanner.nextLine().trim());
            newParcel = new ExpressParcel(id, recipient, weight, sameDay);
        } else {
            System.out.println("錯誤：無效的包裹類型。");
            return;
        }

        OperationResult res = system.registerParcel(newParcel);
        System.out.println(res.getMessage());
    }

    private static void handleSearch(ParcelSystem system, Scanner scanner) {
        System.out.print("查詢方式 (1: 依包裹單號, 2: 依收件人姓名): ");
        String mode = scanner.nextLine().trim();
        if ("1".equals(mode)) {
            System.out.print("請輸入包裹單號: ");
            String id = scanner.nextLine().trim();
            Parcel p = system.findParcel(id);
            if (p != null) {
                System.out.println("查詢結果: " + p.getSummary());
            } else {
                System.out.println("查無符合條件的包裹資料。");
            }
        } else if ("2".equals(mode)) {
            System.out.print("請輸入收件人姓名關鍵字: ");
            String name = scanner.nextLine().trim();
            ArrayList<Parcel> results = system.findParcel(name, true);
            if (results.isEmpty()) {
                System.out.println("查無符合條件的包裹資料。");
            } else {
                double sumFee = 0;
                System.out.println("共找到 " + results.size() + " 筆包裹：");
                for (Parcel p : results) {
                    System.out.println("  " + p.getSummary());
                    sumFee += p.calculateShippingFee();
                }
                System.out.printf("合計運費：%.0f 元%n", sumFee);
            }
        } else {
            System.out.println("錯誤：無效的查詢方式。");
        }
    }

    private static void handleDeliver(ParcelSystem system, Scanner scanner) {
        System.out.print("請輸入欲辦理簽收的包裹單號: ");
        String id = scanner.nextLine().trim();
        OperationResult res = system.deliverParcel(id);
        System.out.println(res.getMessage());
    }
}
