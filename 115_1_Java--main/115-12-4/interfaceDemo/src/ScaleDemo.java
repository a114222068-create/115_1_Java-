public class ScaleDemo2 {
    public static void main(String[] args) {
        Suitcase suitcase = new Suitcase(4);
        suitcase.pack(6);
        suitcase.pack(3);
        Cat cat = new Cat("咪咪", 5);

        weigh("行李箱", suitcase);
        weigh("貓", cat);

        System.out.println(cat.meow());
        Weighable item = cat;
        System.out.println("同一隻貓用 Weighable 變數讀取：" + item.getWeight() + "公斤");

        // 編譯實驗（請在 experiments 副本操作，一次只做一個）：先預測，再刪掉該行開頭的 // 編譯。
        //   實驗 1：item 的宣告型態是 Weighable，能不能呼叫 meow？
        // System.out.println(item.meow());
        //   實驗 2：範例一的包裹也有 getWeight()，但沒有宣告 implements Weighable，能不能放上秤？
        // weigh("包裹", new NormalParcel("書籍", 3));
    }

    // weigh：印出一行「標籤 重量=數字公斤」。
    //   參數型態是介面 Weighable：任何實作了 Weighable 的物件都能傳進來，
    //   而方法裡只能呼叫 Weighable 有宣告的 getWeight()。
    static void weigh(String label, Weighable item) {
        System.out.println(label + " 重量=" + item.getWeight() + "公斤");

        if (item instanceof Cat) {
            Cat cat = (Cat) item;
            System.out.println(cat.meow());
        }
    }
}