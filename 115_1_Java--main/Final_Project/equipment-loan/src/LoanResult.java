// 器材借用系統 SDD 範例
// 對應規格：spec_claude.md「訊息格式」一節；每條 AC 都用它判斷成功或拒絕

// 類別：LoanResult（一次借出或歸還的結果）
// 意義：借出與歸還都可能成功或被拒絕，拒絕時還要說明原因；歸還成功時還有罰金。
// 作用：把「成功與否、要顯示的訊息、罰金」三件事包成一個物件回傳。
//       這樣呼叫端（DemoScenario、AcceptanceCheck）可以直接檢查 isSuccess() 與 getFee()，
//       不用去比對訊息文字。
public class LoanResult {
    // success：true 代表動作成功，false 代表被拒絕。被拒絕時系統狀態完全不變。
    private final boolean success;
    // message：要顯示給櫃台人員看的一行訊息，例如「拒絕：NB-01 已借出」。
    private final String message;
    // fee：這次要收的罰金。只有歸還時可能大於 0；借出或被拒絕時都是 0。
    private final int fee;

    // 建構子：一次給齊三項資料。
    public LoanResult(boolean success, String message, int fee) {
        this.success = success;
        this.message = message;
        this.fee = fee;
    }

    // isSuccess：回傳動作是否成功。
    public boolean isSuccess() {
        return success;
    }

    // getMessage：回傳要顯示的訊息。
    public String getMessage() {
        return message;
    }

    // getFee：回傳罰金金額。
    public int getFee() {
        return fee;
    }
}
