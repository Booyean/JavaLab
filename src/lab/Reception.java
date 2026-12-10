package lab;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class Reception {
    private final LoanLookup lookup;

    public Reception(LoanLookup lookup) {
        this.lookup = Objects.requireNonNull(lookup);
    }

    public Loan requireOpen(AssetId asset) {
        throw new UnsupportedOperationException("TODO");
    }
}
