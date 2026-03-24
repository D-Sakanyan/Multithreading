import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RecursiveAction;

public class Crawler extends RecursiveAction {

    Document document;

    private String origin;
    private String url;
    private int depth;
    Writer writer;

    private static final Set<String> visited = ConcurrentHashMap.newKeySet();

    public Crawler(String url, int depth, Writer writer, String origin) {
        this.url = url;
        this.depth = depth;
        this.writer = writer;
        this.origin = origin;
    }

    @Override
    protected void compute() {

        if (!visited.add(url)) return;
        try {
            Thread.sleep(100);

            writer.write(url, depth);
            document = Jsoup.connect(url).timeout(5000).get();

            Elements links = document.select("a[href]");

            List<Crawler> subtasks = new ArrayList<>();

            for (Element element : links) {
                String absLink = element.absUrl("href");

                if (absLink.isEmpty())
                    continue;
                if (!absLink.startsWith("http"))
                    continue;
                if (visited.contains(absLink))
                    continue;
                if (!sameHost(origin, absLink))
                    continue;

                if (depth < 5)
                    subtasks.add(new Crawler(absLink, depth + 1, writer, origin));
            }
            invokeAll(subtasks);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean sameHost(String url1, String url2) {
        try {
            String h1 = new URI(url1).getHost();
            String h2 = new URI(url2).getHost();
            return h1 != null && h1.equals(h2);
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
