package lab;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.ConcurrentModificationException;
import java.util.Objects;

public final class ReturnDesk {
    private final Ledger ledger;
    private final Clock clock;

    public ReturnDesk(Ledger ledger, Clock clock) {
        this.ledger = Objects.requireNonNull(ledger);
        this.clock = Objects.requireNonNull(clock);
    }

    public BigDecimal complete(AssetId asset, BigDecimal hourlyRate) {
        Loan expected = new Reception(ledger).requireOpen(asset);
        Loan closed = expected.finish(clock.instant());
        Duration duration = Duration.between(expected.start(), closed.end().orElseThrow());
        BigDecimal amount = Fees.charge(duration, hourlyRate);
        if (!ledger.commit(expected, closed, amount)) {
            throw new ConcurrentModificationException("Loan changed");
        }
        return amount;
    }
}
