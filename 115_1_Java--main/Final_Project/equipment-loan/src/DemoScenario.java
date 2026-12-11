// 器材借用系統 SDD 範例
// 對應規格：spec_claude.md「展示情境」一節；成果展示時照這個劇本操作

// 類別：DemoScenario（展示情境）
// 意義：一段照天數排列的固定劇本：第 1 天王小明來借筆電，第 2 天陳老師借投影機……
// 作用：成果展示時執行它，讓觀眾看到借出、拒絕、歸還、罰金與查詢都照規格運作。
//       劇本固定，每次執行的輸出都一樣，方便和 README 寫好的預期輸出逐行比對。
//       （規格的「輸入契約」寫明本版不從鍵盤讀資料，所以不需要處理打錯字的情況。）
public class DemoScenario {
    // main：依天數執行劇本。每個動作印一行「第N天 動作 → 結果訊息」。
    public static void main(String[] args) {
        LoanSystem system = new LoanSystem();
        system.addEquipment(new Laptop("NB-01", "ASUS 筆電"));
        system.addEquipment(new Laptop("NB-02", "Acer 筆電"));
        system.addEquipment(new Camera("CAM-01", "Canon 相機"));
        system.addEquipment(new Projector("PJ-01", "Epson 投影機"));

        Student ming = new Student("S001", "王小明");
        Staff chen = new Staff("T001", "陳老師");

        System.out.println("=== 器材借用系統 展示情境 ===");
        show("第1天 王小明借 NB-01", system.borrow(ming, "NB-01", 1));
        show("第1天 王小明借 CAM-01", system.borrow(ming, "CAM-01", 1));
        show("第2天 王小明借 NB-02", system.borrow(ming, "NB-02", 2));
        show("第2天 陳老師借 NB-01", system.borrow(chen, "NB-01", 2));
        show("第2天 陳老師借 PJ-01", system.borrow(chen, "PJ-01", 2));

        System.out.println("--- 第2天 全部借用中 ---");
        system.printLoans();
        System.out.println("--- 第2天 王小明的借用 ---");
        system.printLoans(ming);

        show("第3天 陳老師還 PJ-01", system.returnEquipment("PJ-01", 3));
        show("第6天 王小明還 CAM-01", system.returnEquipment("CAM-01", 6));
        show("第8天 王小明還 NB-01", system.returnEquipment("NB-01", 8));
        show("第8天 王小明還 NB-02", system.returnEquipment("NB-02", 8));

        System.out.println("--- 第8天 全部借用中 ---");
        system.printLoans();
        System.out.println("--- 第8天 陳老師的借用 ---");
        system.printLoans(chen);
    }

    // show：印出一行「動作說明 → 系統回覆的訊息」。
    private static void show(String action, LoanResult result) {
        System.out.println(action + " → " + result.getMessage());
    }
}
