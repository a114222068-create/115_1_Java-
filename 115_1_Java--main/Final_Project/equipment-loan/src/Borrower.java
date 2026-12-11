// 器材借用系統 SDD 範例
// 對應規格：AC-1.4（學生最多 2 件）、AC-1.5（教職員最多 5 件）

// 介面：Borrower（借用人）
// 意義：凡是能來借器材的人，都要能回答「你是誰」「你是哪一種身分」「你最多能同時借幾件」。
// 作用：LoanSystem 只透過 Borrower 介面和借用人打交道，不必知道對方是學生還是教職員。
//       學生與教職員之間沒有共同的資料要繼承，只是「都會回答這幾個問題」，所以用介面，不用抽象類別。
public interface Borrower {
    // getId：回傳借用人的編號，例如學號 "S001" 或員工編號 "T001"。LoanSystem 用它判斷兩筆借用是不是同一個人。
    String getId();

    // getName：回傳借用人的姓名，報表顯示用。
    String getName();

    // getTypeName：回傳身分名稱，例如「學生」或「教職員」。
    String getTypeName();

    // getMaxItems：回傳這個人最多可以同時借幾件器材。學生 2 件、教職員 5 件。
    int getMaxItems();
}
