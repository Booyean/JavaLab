import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class Demo06 {
    public static void main(String[] args) throws Exception {
        var owners = new ConcurrentHashMap<String, String>();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var first = pool.submit(() -> owners.putIfAbsent("A", "Lin") == null);
            var second = pool.submit(() -> owners.putIfAbsent("A", "Bo") == null);
            System.out.println(first.get() ^ second.get());
        }
    }
}
