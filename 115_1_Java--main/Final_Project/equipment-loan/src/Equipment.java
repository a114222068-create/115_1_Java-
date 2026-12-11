// 器材借用系統 SDD 範例
// 對應規格：plan_claude.md 的 Equipment；spec_claude.md 的 AC-1.1、AC-1.2、AC-2.2、AC-2.3、AC-4.1、AC-4.2

// 類別：Equipment（器材的共同父類別，抽象類別）
// 意義：系統裡每一件可以借的器材，例如筆電、相機、投影機，都有編號、名稱和「是否已借出」這三項資料。
// 作用：把三種器材共同的資料與行為寫在這裡一次；每種器材「借幾天」「逾期每天罰多少」不同，
//       所以這兩個方法宣告成抽象方法，交給子類別各自決定。LoanSystem 只認得 Equipment，
//       不必知道手上拿的是筆電還是相機，這就是多型。
public abstract class Equipment {
    // id：器材編號，例如 "NB-01"。建立後不會改變，所以加上 final。
    private final String id;
    // name：器材名稱，例如 "ASUS 筆電"，只用來顯示。
    private final String name;
    // borrowed：true 代表目前已借出，false 代表在架上可以借。新器材一開始一定是 false。
    private boolean borrowed;

    // 建構子：建立一件新器材。新器材還沒有人借，所以 borrowed 設為 false。
    public Equipment(String id, String name) {
        this.id = id;
        this.name = name;
        this.borrowed = false;
    }

    // getId：回傳器材編號。LoanSystem 用它比對要找的編號，例如比對 "CAM-01"。
    public String getId() {
        return id;
    }

    // getName：回傳器材名稱，報表與訊息顯示用。
    public String getName() {
        return name;
    }

    // isAvailable：回傳這件器材現在能不能借。沒有借出（borrowed 為 false）就是可以借。
    public boolean isAvailable() {
        return !borrowed;
    }

    // markBorrowed：把器材標示為已借出。只有 LoanSystem.borrow 在所有檢查都通過後才會呼叫。
    public void markBorrowed() {
        borrowed = true;
    }

    // markReturned：把器材標示為已歸還，回到可以借的狀態。只有 LoanSystem.returnEquipment 會呼叫。
    public void markReturned() {
        borrowed = false;
    }

    // getTypeName：回傳器材種類的中文名稱，例如「筆電」。每個子類別回傳自己的名稱。
    public abstract String getTypeName();

    // getLoanDays：回傳這種器材可以借幾天。規格規定筆電 7 天、相機 3 天、投影機 1 天（AC-1.1、AC-1.2、AC-4.1）。
    public abstract int getLoanDays();

    // getLateFeePerDay：回傳逾期每天要罰多少元。規格規定筆電 50、相機 100、投影機 200（AC-2.2、AC-2.3、AC-4.2）。
    public abstract int getLateFeePerDay();

    // calculateLateFee：依逾期天數算出罰金。
    // 計算方式對所有器材都一樣：逾期天數乘上「每天罰金」，所以寫在父類別一次就好；
    // 每天罰金由 getLateFeePerDay() 決定，執行時會呼叫實際物件（筆電、相機、投影機）覆寫的版本。
    // 例：筆電逾期 2 天 → 2 × 50 = 100 元；沒有逾期（0 天）→ 0 元。
    public int calculateLateFee(int daysLate) {
        if (daysLate <= 0) {
            return 0;
        }
        return daysLate * getLateFeePerDay();
    }

    // getLabel：把器材排成一段顯示用的文字，例如「NB-01 筆電「ASUS 筆電」」。
    // 借出訊息與借用列表都用這個格式，寫在一個方法裡，格式要改時只改這裡。
    public String getLabel() {
        return id + " " + getTypeName() + "「" + name + "」";
    }
}
