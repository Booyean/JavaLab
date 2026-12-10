package lab;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class DeskWalkthrough {
    private static final class LocalLedger implements Ledger {
        private final Map<AssetId, Loan> rows = new LinkedHashMap<>();
        private final List<BigDecimal> receipts = new ArrayList<>();

        synchronized void open(Loan loan) {
            if (rows.putIfAbsent(loan.asset(), loan) != null) {
                throw new IllegalStateException("Duplicate checkout");
            }
        }

        public synchronized Optional<Loan> find(AssetId asset) {
            return Optional.ofNullable(rows.get(asset));
        }

        public synchronized boolean commit(Loan expected, Loan closed, BigDecimal charge) {
            if (rows.get(expected.asset()) != expected) return false;
            rows.put(closed.asset(), closed);
            receipts.add(charge);
            return true;
        }

        synchronized List<Loan> snapshot() { return List.copyOf(rows.values()); }
        synchronized List<BigDecimal> receipts() { return List.copyOf(receipts); }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Supply the manifest path");
        var start = Instant.parse("2026-01-01T08:00:00Z");
        var cutoff = start.plusSeconds(3600);
        var ledger = new LocalLedger();
        var claims = new Claims();
        var owner = UUID.randomUUID();
        var ids = Manifest.read(Path.of(args[0]));
        for (var asset : ids) {
            if (claims.claim(asset, owner)) ledger.open(Loan.open(asset, start));
        }
        System.out.println("Before return: " + Reports.overdue(ledger.snapshot(), cutoff));
        var target = new AssetId("scope-7");
        var clock = Clock.fixed(cutoff.plusNanos(1), ZoneOffset.UTC);
        var desk = new ReturnDesk(ledger, clock);
        BigDecimal fee = desk.complete(target, new BigDecimal("1.005"));
        claims.release(target, owner);
        System.out.println("Charged: " + fee);
        System.out.println("After return: " + Reports.overdue(ledger.snapshot(), cutoff));
        System.out.println("Receipts: " + ledger.receipts());
    }
}
