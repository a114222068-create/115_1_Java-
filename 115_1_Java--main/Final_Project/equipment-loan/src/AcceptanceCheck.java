// 器材借用系統 SDD 範例
// 對應規格：spec_claude.md 的全部驗收條件（AC）。每個 acXX 方法對應一條 AC。

import java.util.ArrayList;

// 類別：AcceptanceCheck（驗收檢查程式）
// 意義：SDD 的最後一步是「對照規格驗收」。這支程式把 spec_claude.md 的每一條 AC 寫成一段檢查，
//       執行後逐條印出 PASS 或 FAIL，最後印出通過幾條。
// 作用：AI 改了程式之後，不是看 AI 說「我改好了」，而是重新執行這支程式，看全部 AC 是否仍然 PASS。
//       只用 if 與 boolean 判斷，不需要任何測試工具：每條 AC 的「預期」寫成一個 true／false 條件。
// 注意：每條 AC 都建立一個全新的 LoanSystem，讓每條檢查互不影響，前一條的借用不會干擾下一條。
public class AcceptanceCheck {
    // passed、total：記錄目前通過幾條、總共檢查幾條。用 static 是因為整支程式只有一份統計。
    private static int passed = 0;
    private static int total = 0;

    // main：依規格順序執行每一條 AC 的檢查，最後印出總結。
    public static void main(String[] args) {
        System.out.println("=== 器材借用系統 驗收檢查（spec v1.1）===");
        ac11();
        ac12();
        ac13();
        ac14();
        ac15();
        ac16();
        ac17();
        ac21();
        ac22();
        ac23();
        ac24();
        ac25();
        ac31();
        ac32();
        ac33();
        ac41();
        ac42();
        System.out.println("=== 通過 " + passed + " / " + total + " 條 ===");
    }

    // check：記錄一條 AC 的結果。condition 為 true 印 PASS，否則印 FAIL。
    // description 寫「這條 AC 在檢查什麼」，讓失敗時一眼就知道是哪一條規格沒做到。
    private static void check(String acId, String description, boolean condition) {
        total++;
        if (condition) {
            passed++;
            System.out.println("PASS " + acId + " " + description);
        } else {
            System.out.println("FAIL " + acId + " " + description);
        }
    }

    // newSystem：建立驗收用的標準器材清單：筆電兩台、相機兩台、投影機一台。
    // 每條 AC 都從同樣的初始狀態開始，結果才可以重現。
    private static LoanSystem newSystem() {
        LoanSystem system = new LoanSystem();
        system.addEquipment(new Laptop("NB-01", "ASUS 筆電"));
        system.addEquipment(new Laptop("NB-02", "Acer 筆電"));
        system.addEquipment(new Camera("CAM-01", "Canon 相機"));
        system.addEquipment(new Camera("CAM-02", "Sony 相機"));
        system.addEquipment(new Projector("PJ-01", "Epson 投影機"));
        return system;
    }

    // AC-1.1：學生第 1 天借筆電 → 成功，到期日第 8 天，筆電變成不可借。
    private static void ac11() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        LoanResult result = system.borrow(student, "NB-01", 1);
        check("AC-1.1", "學生借筆電成功、到期第8天、器材變不可借",
                result.isSuccess()
                        && result.getMessage().endsWith("到期日 第8天")
                        && !system.isAvailable("NB-01"));
    }

    // AC-1.2：第 2 天借相機 → 相機借期 3 天，到期日第 5 天。
    private static void ac12() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        LoanResult result = system.borrow(student, "CAM-01", 2);
        check("AC-1.2", "相機借期3天：第2天借、第5天到期",
                result.isSuccess() && result.getMessage().endsWith("到期日 第5天"));
    }

    // AC-1.3：借一件已經被別人借走的器材 → 拒絕，借用中筆數不變。
    private static void ac13() {
        LoanSystem system = newSystem();
        system.borrow(new Student("S001", "王小明"), "NB-01", 1);
        LoanResult result = system.borrow(new Student("S002", "李小華"), "NB-01", 2);
        check("AC-1.3", "器材已借出時拒絕，且借用筆數仍為1",
                !result.isSuccess()
                        && result.getMessage().equals("拒絕：NB-01 已借出")
                        && system.getActiveLoanCount() == 1);
    }

    // AC-1.4：學生已借 2 件，再借第 3 件 → 拒絕，訊息寫出上限 2 件。
    private static void ac14() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        system.borrow(student, "NB-01", 1);
        system.borrow(student, "CAM-01", 1);
        LoanResult result = system.borrow(student, "NB-02", 1);
        check("AC-1.4", "學生借第3件被拒絕（上限2件）",
                !result.isSuccess()
                        && result.getMessage().equals("拒絕：王小明 已達借用上限 2 件")
                        && system.countLoans(student) == 2);
    }

    // AC-1.5：教職員上限 5 件 → 借第 3 件仍成功；借滿 5 件後第 6 件被拒絕。
    // 驗收清單只有 5 件器材，所以這條另外多登記一台筆電，才能測到「第 6 件」。
    private static void ac15() {
        LoanSystem system = newSystem();
        system.addEquipment(new Laptop("NB-03", "HP 筆電"));
        Staff staff = new Staff("T001", "陳老師");
        system.borrow(staff, "NB-01", 1);
        system.borrow(staff, "NB-02", 1);
        LoanResult third = system.borrow(staff, "CAM-01", 1);
        system.borrow(staff, "CAM-02", 1);
        system.borrow(staff, "PJ-01", 1);
        LoanResult sixth = system.borrow(staff, "NB-03", 1);
        check("AC-1.5", "教職員第3件成功、第6件被拒絕（上限5件）",
                third.isSuccess()
                        && !sixth.isSuccess()
                        && sixth.getMessage().equals("拒絕：陳老師 已達借用上限 5 件")
                        && system.countLoans(staff) == 5);
    }

    // AC-1.6：借一個不存在的器材編號 → 拒絕「查無器材」。
    private static void ac16() {
        LoanSystem system = newSystem();
        LoanResult result = system.borrow(new Student("S001", "王小明"), "XX-99", 1);
        check("AC-1.6", "器材編號不存在時拒絕",
                !result.isSuccess()
                        && result.getMessage().equals("拒絕：查無器材 XX-99")
                        && system.getActiveLoanCount() == 0);
    }

    // AC-1.7：同時違反兩條規則（學生已借滿 2 件，又去借一件已借出的器材）
    //         → 依「檢查順序」先回報「已借出」，不是回報「已達上限」。
    private static void ac17() {
        LoanSystem system = newSystem();
        Student first = new Student("S001", "王小明");
        Student second = new Student("S002", "李小華");
        system.borrow(first, "NB-01", 1);
        system.borrow(second, "NB-02", 1);
        system.borrow(second, "CAM-01", 1);
        LoanResult result = system.borrow(second, "NB-01", 2);
        check("AC-1.7", "同時違反兩條規則時，依檢查順序回報「已借出」",
                result.getMessage().equals("拒絕：NB-01 已借出"));
    }

    // AC-2.1：到期日當天歸還、或提早歸還 → 成功、未逾期、罰金 0，器材變回可借。
    private static void ac21() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        system.borrow(student, "NB-01", 1);
        LoanResult onDueDay = system.returnEquipment("NB-01", 8);
        system.borrow(student, "CAM-01", 1);
        LoanResult early = system.returnEquipment("CAM-01", 2);
        check("AC-2.1", "到期日當天或提早歸還不罰款，器材回到可借",
                onDueDay.isSuccess()
                        && onDueDay.getFee() == 0
                        && onDueDay.getMessage().equals("成功：NB-01 歸還，未逾期，罰金 0 元")
                        && early.getFee() == 0
                        && system.isAvailable("NB-01")
                        && system.countLoans(student) == 0);
    }

    // AC-2.2：筆電第 1 天借（第 8 天到期），第 10 天還 → 逾期 2 天，罰金 2 × 50 = 100 元。
    private static void ac22() {
        LoanSystem system = newSystem();
        system.borrow(new Student("S001", "王小明"), "NB-01", 1);
        LoanResult result = system.returnEquipment("NB-01", 10);
        check("AC-2.2", "筆電逾期2天罰金100元",
                result.isSuccess()
                        && result.getFee() == 100
                        && result.getMessage().equals("成功：NB-01 歸還，逾期 2 天，罰金 100 元"));
    }

    // AC-2.3：相機第 1 天借（第 4 天到期），第 5 天還 → 逾期 1 天，罰金 1 × 100 = 100 元。
    private static void ac23() {
        LoanSystem system = newSystem();
        system.borrow(new Student("S001", "王小明"), "CAM-01", 1);
        LoanResult result = system.returnEquipment("CAM-01", 5);
        check("AC-2.3", "相機逾期1天罰金100元", result.isSuccess() && result.getFee() == 100);
    }

    // AC-2.4：歸還一件根本沒被借走的器材 → 拒絕「目前沒有借出」。
    private static void ac24() {
        LoanSystem system = newSystem();
        LoanResult result = system.returnEquipment("NB-02", 3);
        check("AC-2.4", "歸還未借出的器材時拒絕",
                !result.isSuccess() && result.getMessage().equals("拒絕：NB-02 目前沒有借出"));
    }

    // AC-2.5：歸還一個不存在的器材編號 → 拒絕「查無器材」。
    private static void ac25() {
        LoanSystem system = newSystem();
        LoanResult result = system.returnEquipment("XX-99", 3);
        check("AC-2.5", "歸還不存在的器材編號時拒絕",
                !result.isSuccess() && result.getMessage().equals("拒絕：查無器材 XX-99"));
    }

    // AC-3.1：查詢全部借用中紀錄 → 一筆一行，依借出先後，格式符合規格。
    private static void ac31() {
        LoanSystem system = newSystem();
        system.borrow(new Student("S001", "王小明"), "NB-01", 1);
        system.borrow(new Staff("T001", "陳老師"), "CAM-01", 2);
        ArrayList<String> lines = system.loanLines();
        check("AC-3.1", "全部列表兩行、依借出先後、格式正確",
                lines.size() == 2
                        && lines.get(0).equals("NB-01 筆電「ASUS 筆電」｜王小明（學生）｜第1天借出｜第8天到期")
                        && lines.get(1).equals("CAM-01 相機「Canon 相機」｜陳老師（教職員）｜第2天借出｜第5天到期"));
    }

    // AC-3.2：查詢指定借用人 → 只列出他的紀錄。
    private static void ac32() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        system.borrow(student, "NB-01", 1);
        system.borrow(new Staff("T001", "陳老師"), "CAM-01", 2);
        system.borrow(student, "CAM-02", 3);
        ArrayList<String> lines = system.loanLines(student);
        check("AC-3.2", "指定借用人只列出自己的2筆",
                lines.size() == 2
                        && lines.get(0).startsWith("NB-01 ")
                        && lines.get(1).startsWith("CAM-02 "));
    }

    // AC-3.3：沒有任何借用時 → 兩種查詢都得到空清單（printLoans 會印「目前沒有借用紀錄」）。
    private static void ac33() {
        LoanSystem system = newSystem();
        Student student = new Student("S001", "王小明");
        check("AC-3.3", "沒有借用紀錄時兩種查詢都是空的",
                system.loanLines().isEmpty() && system.loanLines(student).isEmpty());
    }

    // AC-4.1（v1.1 新增）：投影機借期 1 天 → 第 3 天借，第 4 天到期。
    private static void ac41() {
        LoanSystem system = newSystem();
        LoanResult result = system.borrow(new Staff("T001", "陳老師"), "PJ-01", 3);
        check("AC-4.1", "投影機借期1天：第3天借、第4天到期",
                result.isSuccess() && result.getMessage().endsWith("到期日 第4天"));
    }

    // AC-4.2（v1.1 新增）：投影機第 3 天借（第 4 天到期），第 5 天還 → 逾期 1 天，罰金 200 元。
    private static void ac42() {
        LoanSystem system = newSystem();
        system.borrow(new Staff("T001", "陳老師"), "PJ-01", 3);
        LoanResult result = system.returnEquipment("PJ-01", 5);
        check("AC-4.2", "投影機逾期1天罰金200元", result.isSuccess() && result.getFee() == 200);
    }
}
