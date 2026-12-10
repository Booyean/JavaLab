import java.util.Comparator;
import java.util.List;

public class Demo04 {
    record Reading(String asset, int minutes) {}

    public static void main(String[] args) {
        var rows = List.of(new Reading("B", 80), new Reading("A", 60),
                           new Reading("B", 70), new Reading("C", 15));
        List<String> ids = rows.stream()
                .filter(row -> row.minutes() >= 60)
                .map(Reading::asset)
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
        System.out.println(ids);
    }
}
