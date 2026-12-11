// 器材借用系統 SDD 範例
// 對應規格：AC-1.1（筆電借期 7 天）、AC-2.2（筆電逾期每天 50 元）

// 類別：Laptop（筆電，Equipment 的子類別）
// 意義：可以外借的筆記型電腦。
// 作用：只需要回答三個問題：種類叫什麼、借幾天、逾期每天罰多少。
//       編號、名稱、借出狀態與罰金計算都繼承自 Equipment，這裡不用重寫。
public class Laptop extends Equipment {
    // 建構子：把編號與名稱交給父類別 Equipment 的建構子保存。
    public Laptop(String id, String name) {
        super(id, name);
    }

    // getTypeName：筆電的種類名稱固定是「筆電」。
    @Override
    public String getTypeName() {
        return "筆電";
    }

    // getLoanDays：規格 AC-1.1 規定筆電可以借 7 天。
    @Override
    public int getLoanDays() {
        return 7;
    }

    // getLateFeePerDay：規格 AC-2.2 規定筆電逾期每天罰 50 元。
    @Override
    public int getLateFeePerDay() {
        return 50;
    }
}
