import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

public class Demo08 {
    record Receipt(String asset, Instant issuedAt) {}

    static Receipt issue(String asset, Clock clock) {
        return new Receipt(asset, clock.instant());
    }

    public static void main(String[] args) {
        var t = Instant.parse("2026-01-01T00:00:00Z");
        var clock = Clock.fixed(t, ZoneOffset.UTC);
        Receipt before = issue("A", clock);
        Receipt after = issue("A", Clock.offset(clock, Duration.ofSeconds(1)));
        System.out.println(Duration.between(before.issuedAt(), after.issuedAt()).getSeconds());
    }
}
