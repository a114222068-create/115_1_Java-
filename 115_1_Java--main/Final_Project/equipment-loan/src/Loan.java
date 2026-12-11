// 器材借用系統 SDD 範例
// 對應規格：AC-1.1（到期日 = 借出日 + 借期）、AC-2.1～AC-2.3（逾期天數的算法）

// 類別：Loan（一筆借用紀錄）
// 意義：「誰、在第幾天、借了哪件器材、第幾天要還」這四件事合起來就是一筆借用。
// 作用：借出成功時由 LoanSystem 建立，放進「借用中清單」；歸還時從清單移除。
//       到期日在建立時就算好，之後不會再變。
public class Loan {
    // equipment：被借走的器材。型態是 Equipment，所以筆電、相機、投影機都能放進來。
    private final Equipment equipment;
    // borrower：借用人。型態是 Borrower 介面，所以學生、教職員都能放進來。
    private final Borrower borrower;
    // borrowDay：借出那天是第幾天，例如第 1 天。
    private final int borrowDay;
    // dueDay：最晚要在第幾天歸還。等於 borrowDay 加上器材的借期。
    private final int dueDay;

    // 建構子：建立一筆借用紀錄，並立刻算出到期日。
    // 例：第 1 天借筆電（借期 7 天）→ dueDay = 1 + 7 = 8，也就是第 8 天當天以前還都不算逾期。
    public Loan(Equipment equipment, Borrower borrower, int borrowDay) {
        this.equipment = equipment;
        this.borrower = borrower;
        this.borrowDay = borrowDay;
        this.dueDay = borrowDay + equipment.getLoanDays();
    }

    // getEquipment：回傳被借走的器材。
    public Equipment getEquipment() {
        return equipment;
    }

    // getBorrower：回傳借用人。
    public Borrower getBorrower() {
        return borrower;
    }

    // getBorrowDay：回傳借出日。
    public int getBorrowDay() {
        return borrowDay;
    }

    // getDueDay：回傳到期日。
    public int getDueDay() {
        return dueDay;
    }

    // daysLateOn：如果在 returnDay 這天歸還，會逾期幾天。
    // 規格 AC-2.1 寫明「到期日當天歸還不算逾期」，所以是 returnDay 減 dueDay，不是減 borrowDay。
    // 例：到期日第 8 天，第 8 天還 → 0 天；第 10 天還 → 2 天；第 5 天提早還 → 0 天（不會是負數）。
    public int daysLateOn(int returnDay) {
        int daysLate = returnDay - dueDay;
        if (daysLate < 0) {
            return 0;
        }
        return daysLate;
    }
}
