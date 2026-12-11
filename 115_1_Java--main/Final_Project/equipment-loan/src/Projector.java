// 器材借用系統 SDD 範例
// 對應規格：spec v1.1 新增的 US-4；AC-4.1（投影機借期 1 天）、AC-4.2（投影機逾期每天 200 元）

// 類別：Projector（投影機，Equipment 的子類別）
// 意義：規格 v1.1 的變更需求「新增投影機」才加入的器材種類。
// 作用：示範「先改規格、再改程式」時，因為 LoanSystem 只認得 Equipment，
//       新增一種器材只要多寫這一個子類別，借出、歸還、罰金、報表的程式都不用改。
public class Projector extends Equipment {
    // 建構子：把編號與名稱交給父類別 Equipment 的建構子保存。
    public Projector(String id, String name) {
        super(id, name);
    }

    // getTypeName：投影機的種類名稱固定是「投影機」。
    @Override
    public String getTypeName() {
        return "投影機";
    }

    // getLoanDays：規格 AC-4.1 規定投影機只能借 1 天（當天借、隔天還）。
    @Override
    public int getLoanDays() {
        return 1;
    }

    // getLateFeePerDay：規格 AC-4.2 規定投影機逾期每天罰 200 元。
    @Override
    public int getLateFeePerDay() {
        return 200;
    }
}
