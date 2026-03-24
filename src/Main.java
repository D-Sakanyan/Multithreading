import java.util.concurrent.ForkJoinPool;

public class Main {
    public static void main(String[] args) {
        String url = "https://sendel.ru/";
        Writer writer = new Writer("file");

        ForkJoinPool pool = new ForkJoinPool(4);
        Crawler crawler = new Crawler(url, 0, writer, url);
        pool.invoke(crawler);
        pool.shutdown();
        writer.close();
    }
}
