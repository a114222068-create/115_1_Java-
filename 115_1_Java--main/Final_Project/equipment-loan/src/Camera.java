// 器材借用系統 SDD 範例
// 對應規格：AC-1.2（相機借期 3 天）、AC-2.3（相機逾期每天 100 元）

// 類別：Camera（相機，Equipment 的子類別）
// 意義：可以外借的數位相機。相機比較貴重、需求也多，所以借期比筆電短、逾期罰金比筆電高。
// 作用：和 Laptop 一樣只回答三個問題；差別只在回傳的數字不同。
public class Camera extends Equipment {
    // 建構子：把編號與名稱交給父類別 Equipment 的建構子保存。
    public Camera(String id, String name) {
        super(id, name);
    }

    // getTypeName：相機的種類名稱固定是「相機」。
    @Override
    public String getTypeName() {
        return "相機";
    }

    // getLoanDays：規格 AC-1.2 規定相機可以借 3 天。
    @Override
    public int getLoanDays() {
        return 3;
    }

    // getLateFeePerDay：規格 AC-2.3 規定相機逾期每天罰 100 元。
    @Override
    public int getLateFeePerDay() {
        return 100;
    }
}
