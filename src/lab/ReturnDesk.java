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
        throw new UnsupportedOperationException("TODO");
    }
}
