// 器材借用系統 SDD 範例
// 對應規格：US-1 借出（AC-1.1～1.7）、US-2 歸還（AC-2.1～2.5）、US-3 查詢（AC-3.1～3.3）

import java.util.ArrayList;

// 類別：LoanSystem（借用櫃台）
// 意義：整個系統的櫃台，管理「有哪些器材」與「目前誰借了什麼」。
// 作用：提供借出、歸還、查詢三個功能，並負責檢查規格裡的每一條規則。
//       它只透過 Equipment 與 Borrower 這兩個型態工作，所以新增器材種類或借用人身分時，這個類別不必修改。
public class LoanSystem {
    // inventory：所有登記在系統裡的器材，不論有沒有借出。
    private final ArrayList<Equipment> inventory = new ArrayList<>();
    // activeLoans：目前「借用中」的紀錄。歸還成功後，該筆紀錄會從這裡移除。
    private final ArrayList<Loan> activeLoans = new ArrayList<>();

    // addEquipment：把一件器材登記到系統。參數型態是 Equipment，所以 new Laptop、new Camera、new Projector 都能傳進來。
    public void addEquipment(Equipment equipment) {
        inventory.add(equipment);
    }

    // indexOfEquipment：用編號找器材在 inventory 清單裡的位置。
    // 找到就回傳索引（0、1、2……）；整份清單都找不到就回傳 -1，代表「沒有這件器材」。
    // 這和第 4 週在陣列裡找資料的寫法相同。例：清單第一件是 NB-01，indexOfEquipment("NB-01") 回傳 0；
    // indexOfEquipment("XX-99") 回傳 -1。
    private int indexOfEquipment(String equipmentId) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getId().equals(equipmentId)) {
                return i;
            }
        }
        return -1;
    }

    // hasEquipment：回傳系統裡有沒有這個編號的器材。
    public boolean hasEquipment(String equipmentId) {
        return indexOfEquipment(equipmentId) != -1;
    }

    // isAvailable：回傳這個編號的器材現在能不能借。呼叫前要先確認 hasEquipment 為 true。
    // 驗收檢查用它確認借出後器材變成不可借、歸還後又變回可借。
    public boolean isAvailable(String equipmentId) {
        return inventory.get(indexOfEquipment(equipmentId)).isAvailable();
    }

    // countLoans：算出某位借用人目前借了幾件。用編號比對是不是同一個人。
    public int countLoans(Borrower borrower) {
        int count = 0;
        for (Loan loan : activeLoans) {
            if (loan.getBorrower().getId().equals(borrower.getId())) {
                count++;
            }
        }
        return count;
    }

    // getActiveLoanCount：回傳目前全部借用中的筆數。驗收檢查用它確認「被拒絕時狀態沒有改變」。
    public int getActiveLoanCount() {
        return activeLoans.size();
    }

    // borrow：借出一件器材。
    // 規格「檢查順序」（規則 R5）規定一次只回報一個原因，依下列順序檢查，第一個不通過就拒絕並結束：
    //   1. 器材編號不存在 → 拒絕（AC-1.6）
    //   2. 器材已被借走   → 拒絕（AC-1.3）
    //   3. 借用人已達上限 → 拒絕（AC-1.4）
    // 全部通過才建立 Loan、把器材標成已借出（AC-1.1、AC-1.2、AC-1.5）。被拒絕時不改變任何資料。
    public LoanResult borrow(Borrower borrower, String equipmentId, int day) {
        int index = indexOfEquipment(equipmentId);
        if (index == -1) {
            return new LoanResult(false, "拒絕：查無器材 " + equipmentId, 0);
        }
        Equipment equipment = inventory.get(index);
        if (!equipment.isAvailable()) {
            return new LoanResult(false, "拒絕：" + equipmentId + " 已借出", 0);
        }
        if (countLoans(borrower) >= borrower.getMaxItems()) {
            return new LoanResult(false, "拒絕：" + borrower.getName() + " 已達借用上限 "
                    + borrower.getMaxItems() + " 件", 0);
        }

        Loan loan = new Loan(equipment, borrower, day);
        activeLoans.add(loan);
        equipment.markBorrowed();
        return new LoanResult(true, "成功：" + borrower.getName() + " 借出 " + equipment.getLabel()
                + "，到期日 第" + loan.getDueDay() + "天", 0);
    }

    // returnEquipment：歸還一件器材，並計算罰金。
    // 步驟：
    //   1. 在 activeLoans 找這件器材的借用紀錄。
    //   2. 找到時算逾期天數與罰金（AC-2.1～2.3），移除紀錄，把器材標回可借。
    //   3. 找不到時分兩種拒絕：系統根本沒有這件器材（AC-2.5），或器材在架上沒被借（AC-2.4）。
    // 輸入契約：returnDay 不會早於借出日，所以這裡不檢查「還在借之前」這種情況。
    public LoanResult returnEquipment(String equipmentId, int returnDay) {
        for (int i = 0; i < activeLoans.size(); i++) {
            Loan loan = activeLoans.get(i);
            Equipment equipment = loan.getEquipment();
            if (equipment.getId().equals(equipmentId)) {
                int daysLate = loan.daysLateOn(returnDay);
                int fee = equipment.calculateLateFee(daysLate);
                activeLoans.remove(i);
                equipment.markReturned();
                String lateText;
                if (daysLate == 0) {
                    lateText = "未逾期";
                } else {
                    lateText = "逾期 " + daysLate + " 天";
                }
                return new LoanResult(true, "成功：" + equipmentId + " 歸還，" + lateText
                        + "，罰金 " + fee + " 元", fee);
            }
        }

        if (!hasEquipment(equipmentId)) {
            return new LoanResult(false, "拒絕：查無器材 " + equipmentId, 0);
        }
        return new LoanResult(false, "拒絕：" + equipmentId + " 目前沒有借出", 0);
    }

    // loanLines（不帶參數）：把全部借用中紀錄轉成文字，一筆一行，依借出先後排列（AC-3.1）。
    public ArrayList<String> loanLines() {
        ArrayList<String> lines = new ArrayList<>();
        for (Loan loan : activeLoans) {
            lines.add(formatLoan(loan));
        }
        return lines;
    }

    // loanLines（帶 Borrower 參數）：和上一個方法同名，但只轉出這位借用人的紀錄（AC-3.2）。
    // 兩個方法名稱相同、參數不同，這就是第 10 週學的「過載」：呼叫端有沒有傳借用人，決定執行哪一個版本。
    public ArrayList<String> loanLines(Borrower borrower) {
        ArrayList<String> lines = new ArrayList<>();
        for (Loan loan : activeLoans) {
            if (loan.getBorrower().getId().equals(borrower.getId())) {
                lines.add(formatLoan(loan));
            }
        }
        return lines;
    }

    // printLoans（不帶參數）：印出全部借用中紀錄；沒有任何紀錄時印「目前沒有借用紀錄」（AC-3.1、AC-3.3）。
    public void printLoans() {
        printLines(loanLines(), "目前沒有借用紀錄");
    }

    // printLoans（帶 Borrower 參數）：只印這位借用人的紀錄；他沒借東西時印「<姓名> 目前沒有借用紀錄」（AC-3.2、AC-3.3）。
    public void printLoans(Borrower borrower) {
        printLines(loanLines(borrower), borrower.getName() + " 目前沒有借用紀錄");
    }

    // formatLoan：把一筆紀錄排成規格規定的一行格式。
    // 例：「NB-01 筆電「ASUS 筆電」｜王小明（學生）｜第1天借出｜第8天到期」
    private String formatLoan(Loan loan) {
        Borrower borrower = loan.getBorrower();
        return loan.getEquipment().getLabel() + "｜" + borrower.getName() + "（" + borrower.getTypeName() + "）｜第"
                + loan.getBorrowDay() + "天借出｜第" + loan.getDueDay() + "天到期";
    }

    // printLines：兩個 printLoans 共用的輸出步驟。清單是空的就印 emptyMessage，否則逐行印出。
    private void printLines(ArrayList<String> lines, String emptyMessage) {
        if (lines.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (String line : lines) {
            System.out.println(line);
        }
    }
}
