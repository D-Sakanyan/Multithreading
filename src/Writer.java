import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Writer {
    private final PrintWriter writer;

    public Writer(String file) {
        try {
            this.writer = new PrintWriter(new FileWriter(file));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public synchronized void write(String url, int depth) {
        writer.println("\t".repeat(depth) + url);
        writer.flush();
    }

    public void close() {
        writer.close();
    }
}
