// 器材借用系統 SDD 範例
// 對應規格：AC-1.4（學生最多同時借 2 件）

// 類別：Student（學生，實作 Borrower 介面）
// 意義：來借器材的學生。
// 作用：保存學號與姓名，並告訴 LoanSystem「學生最多同時借 2 件」。
public class Student implements Borrower {
    // id：學號，例如 "S001"。
    private final String id;
    // name：學生姓名，例如「王小明」。
    private final String name;

    // 建構子：建立一位學生，記下學號與姓名。
    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // getId：回傳學號。
    @Override
    public String getId() {
        return id;
    }

    // getName：回傳學生姓名。
    @Override
    public String getName() {
        return name;
    }

    // getTypeName：身分名稱固定是「學生」。
    @Override
    public String getTypeName() {
        return "學生";
    }

    // getMaxItems：規格 AC-1.4 規定學生最多同時借 2 件。
    @Override
    public int getMaxItems() {
        return 2;
    }
}
