import java.util.Map;
import java.util.Optional;

public class Demo03 {
    interface Directory {
        Optional<String> ownerOf(String asset);
    }

    static String label(Directory directory, String asset) {
        return directory.ownerOf(asset).orElse("unassigned");
    }

    public static void main(String[] args) {
        var rows = Map.of("A", "Lin");
        Directory local = key -> Optional.ofNullable(rows.get(key));
        System.out.println(label(local, "A"));
        System.out.println(label(key -> Optional.empty(), "A"));
    }
}
