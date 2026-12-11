// 器材借用系統 SDD 範例
// 對應規格：AC-1.5（教職員最多同時借 5 件）

// 類別：Staff（教職員，實作 Borrower 介面）
// 意義：來借器材的老師或職員。上課常需要多件器材，所以上限比學生高。
// 作用：保存員工編號與姓名，並告訴 LoanSystem「教職員最多同時借 5 件」。
public class Staff implements Borrower {
    // id：員工編號，例如 "T001"。
    private final String id;
    // name：教職員姓名，例如「陳老師」。
    private final String name;

    // 建構子：建立一位教職員，記下員工編號與姓名。
    public Staff(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // getId：回傳員工編號。
    @Override
    public String getId() {
        return id;
    }

    // getName：回傳教職員姓名。
    @Override
    public String getName() {
        return name;
    }

    // getTypeName：身分名稱固定是「教職員」。
    @Override
    public String getTypeName() {
        return "教職員";
    }

    // getMaxItems：規格 AC-1.5 規定教職員最多同時借 5 件。
    @Override
    public int getMaxItems() {
        return 5;
    }
}
