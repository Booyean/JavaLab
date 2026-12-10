package lab;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class Loan {
    private final AssetId asset;
    private final Instant start;
    private final Instant end;

    private Loan(AssetId asset, Instant start, Instant end) {
        this.asset = Objects.requireNonNull(asset);
        this.start = Objects.requireNonNull(start);
        this.end = end;
    }

    public static Loan open(AssetId asset, Instant start) {
        throw new UnsupportedOperationException("TODO");
    }

    public Loan finish(Instant time) {
        throw new UnsupportedOperationException("TODO");
    }

    public AssetId asset() { return asset; }
    public Instant start() { return start; }
    public Optional<Instant> end() { return Optional.ofNullable(end); }
}
