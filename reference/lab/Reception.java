package lab;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class Reception {
    private final LoanLookup lookup;

    public Reception(LoanLookup lookup) {
        this.lookup = Objects.requireNonNull(lookup);
    }

    public Loan requireOpen(AssetId asset) {
        Loan loan = lookup.find(asset)
                .orElseThrow(() -> new NoSuchElementException("Unknown asset: " + asset.value()));
        if (loan.end().isPresent()) {
            throw new IllegalStateException("Already returned");
        }
        return loan;
    }
}
