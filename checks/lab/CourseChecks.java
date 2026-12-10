package lab;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;

public final class CourseChecks {
    private static final Instant T = Instant.parse("2026-01-01T00:00:00Z");
    private static int failures;
    private static int cases;
    private static String selected;

    interface Case { void run() throws Exception; }

    static void test(String id, String name, Case body) {
        if (!selected.equals("all") && !selected.equals(id)) return;
        cases++;
        try {
            body.run();
            System.out.println("PASS " + id + " " + name);
        } catch (Exception | AssertionError e) {
            failures++;
            System.err.println("FAIL " + id + " " + name + " -> " + e);
        }
    }

    static void eq(Object want, Object got) {
        if (!Objects.equals(want, got)) {
            throw new AssertionError("expected <" + want + "> but got <" + got + ">");
        }
    }

    static <E extends Exception> E expect(Class<E> kind, Case action) throws Exception {
        try { action.run(); }
        catch (Exception e) {
            if (kind.isInstance(e)) return kind.cast(e);
            throw new AssertionError("expected " + kind.getSimpleName() + ", got " + e);
        }
        throw new AssertionError("missing exception " + kind.getSimpleName());
    }

    static AssetId id(String value) { return new AssetId(value); }
    static Loan loan(String value) { return Loan.open(id(value), T); }

    public static void main(String[] args) {
        selected = args[0];
        test("01", "canonical value and hash lookup", () -> {
            eq("A-7", id(" a-7 ").value());
            eq(3, Map.of(id("A-7"), 3).get(id(" a-7 ")));
        });
        test("01", "reject malformed and null", () -> {
            for (String value : List.of("", " ", "1A", "A B", "X/4"))
                expect(IllegalArgumentException.class, () -> id(value));
            expect(NullPointerException.class, () -> id(null));
        });
        test("02", "immutable transition including zero duration", () -> {
            Loan first = loan("A");
            Loan closed = first.finish(T);
            eq(Optional.empty(), first.end());
            eq(Optional.of(T), closed.end());
            eq(first.start(), closed.start());
            eq(first.asset(), closed.asset());
            expect(IllegalStateException.class, () -> closed.finish(T.plusSeconds(1)));
        });
        test("02", "invalid times and inputs", () -> {
            expect(IllegalArgumentException.class, () -> loan("A").finish(T.minusNanos(1)));
            expect(NullPointerException.class, () -> Loan.open(null, T));
            expect(NullPointerException.class, () -> Loan.open(id("A"), null));
            expect(NullPointerException.class, () -> loan("A").finish(null));
        });
        test("03", "present / missing / closed", () -> {
            Loan open = loan("A");
            Map<AssetId,Loan> rows = Map.of(id("A"), open, id("B"), loan("B").finish(T));
            Reception desk = new Reception(key -> Optional.ofNullable(rows.get(key)));
            eq(open, desk.requireOpen(id("A")));
            expect(NoSuchElementException.class, () -> desk.requireOpen(id("X")));
            expect(IllegalStateException.class, () -> desk.requireOpen(id("B")));
        });
        test("03", "infrastructure failure reaches caller", () -> {
            var offline = new IllegalStateException("offline");
            Reception desk = new Reception(key -> { throw offline; });
            eq(offline, expect(IllegalStateException.class, () -> desk.requireOpen(id("A"))));
        });
        test("04", "strict cutoff / distinct / sorted / unmodifiable", () -> {
            var rows = List.of(loan("Z"), Loan.open(id("E"), T.plusSeconds(1)), loan("B"),
                    loan("z"), loan("C").finish(T));
            List<AssetId> result = Reports.overdue(rows, T.plusSeconds(1));
            eq(List.of(id("B"), id("Z")), result);
            expect(UnsupportedOperationException.class, () -> result.add(id("X")));
            eq(List.of(), Reports.overdue(List.of(), T));
        });
        test("05", "UTF-8 lines, order, duplicates, empty file", () -> {
            Path file = Files.createTempFile("manifest", ".txt");
            try {
                Files.writeString(file, " b \r\nA\nb\n");
                eq(List.of(id("B"), id("A"), id("B")), Manifest.read(file));
                Files.writeString(file, "");
                eq(List.of(), Manifest.read(file));
            } finally { Files.deleteIfExists(file); }
        });
        test("05", "diagnostic and missing file", () -> {
            Path file = Files.createTempFile("manifest", ".txt");
            try {
                Files.writeString(file, "A\n\nB");
                IOException e = expect(IOException.class, () -> Manifest.read(file));
                eq(true, e.getMessage().contains("line 2"));
                eq(true, e.getCause() instanceof IllegalArgumentException);
            } finally { Files.deleteIfExists(file); }
            expect(IOException.class, () -> Manifest.read(file));
        });
        test("06", "ownership through release and re-claim", () -> {
            Claims claims = new Claims();
            UUID old = UUID.randomUUID(), fresh = UUID.randomUUID();
            eq(true, claims.claim(id("A"), old));
            eq(false, claims.claim(id("A"), old));
            eq(false, claims.release(id("A"), fresh));
            eq(true, claims.release(id("A"), old));
            eq(true, claims.claim(id("A"), fresh));
            eq(false, claims.release(id("A"), old));
            eq(true, claims.claim(id("B"), old));
        });
        test("06", "simultaneous claims", () -> {
            Claims claims = new Claims();
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Boolean>> attempts = new ArrayList<>();
            try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
                for (int i = 0; i < 64; i++) {
                    attempts.add(pool.submit(() -> {
                        start.await();
                        return claims.claim(id("X"), UUID.randomUUID());
                    }));
                }
                start.countDown();
                int winners = 0;
                for (var attempt : attempts) if (attempt.get(5, TimeUnit.SECONDS)) winners++;
                eq(1, winners);
            }
        });
        test("07", "zero / exact hour / nanosecond / round once", () -> {
            var rate = new BigDecimal("1.005");
            eq(new BigDecimal("0.00"), Fees.charge(Duration.ZERO, rate));
            eq(new BigDecimal("1.01"), Fees.charge(Duration.ofHours(1), rate));
            eq(new BigDecimal("2.01"), Fees.charge(Duration.ofHours(1).plusNanos(1), rate));
            eq(new BigDecimal("1.01"), Fees.charge(Duration.ofNanos(1), rate));
            eq(new BigDecimal("0.00"), Fees.charge(Duration.ofDays(4), BigDecimal.ZERO));
        });
        test("07", "reject negatives", () -> {
            expect(IllegalArgumentException.class, () -> Fees.charge(Duration.ofNanos(-1), BigDecimal.ONE));
            expect(IllegalArgumentException.class, () -> Fees.charge(Duration.ZERO, BigDecimal.ONE.negate()));
        });
        test("08", "return, receipt and replay", () -> {
            MemoryLedger store = new MemoryLedger();
            ReturnDesk desk = new ReturnDesk(store, Clock.fixed(T.plusSeconds(3601), ZoneOffset.UTC));
            eq(new BigDecimal("6.00"), desk.complete(id("A"), new BigDecimal("3")));
            eq(Optional.of(T.plusSeconds(3601)), store.row.end());
            eq(List.of(new BigDecimal("6.00")), store.receipts);
            expect(IllegalStateException.class, () -> desk.complete(id("A"), BigDecimal.ONE));
            eq(1, store.receipts.size());
        });
        test("08", "conflict and failed validation publish nothing", () -> {
            MemoryLedger store = new MemoryLedger();
            store.reject = true;
            ReturnDesk desk = new ReturnDesk(store, Clock.fixed(T, ZoneOffset.UTC));
            expect(NoSuchElementException.class, () -> desk.complete(id("X"), BigDecimal.ONE));
            expect(IllegalArgumentException.class, () -> desk.complete(id("A"), BigDecimal.ONE.negate()));
            eq(0, store.attempts);
            expect(ConcurrentModificationException.class, () -> desk.complete(id("A"), BigDecimal.ONE));
            eq(1, store.attempts);
            eq(Optional.empty(), store.row.end());
            eq(List.of(), store.receipts);
        });
        System.out.printf("%d passed, %d failed%n", cases - failures, failures);
        if (cases == 0 || failures != 0) System.exit(1);
    }

    static final class MemoryLedger implements Ledger {
        Loan row = loan("A");
        List<BigDecimal> receipts = new ArrayList<>();
        boolean reject;
        int attempts;

        public synchronized Optional<Loan> find(AssetId key) {
            return row.asset().equals(key) ? Optional.of(row) : Optional.empty();
        }
        public synchronized boolean commit(Loan expected, Loan closed, BigDecimal charge) {
            attempts++;
            if (reject || row != expected) return false;
            row = closed;
            receipts.add(charge);
            return true;
        }
    }
}
