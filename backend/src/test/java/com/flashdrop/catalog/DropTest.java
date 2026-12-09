package com.flashdrop.catalog;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DropTest {

    private static final Instant START = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant END = Instant.parse("2026-12-01T12:00:00Z");

    // Helper: a valid drop, so every test starts from the same known state
    private Drop newDrop() {
        Product product = new Product("Air Jordan 1", "Nike", null, null);
        return new Drop(product, "Jordan Drop", new BigDecimal("199.99"), START, END, 2);
    }

    // --- State machine ---

    @Test
    void newDrop_isScheduled() {
        Drop drop = newDrop();

        assertThat(drop.getStatus()).isEqualTo(DropStatus.SCHEDULED);
    }

    @Test
    void goLive_fromScheduled_becomesLive() {
        Drop drop = newDrop();

        drop.goLive();

        assertThat(drop.getStatus()).isEqualTo(DropStatus.LIVE);
    }

    @Test
    void goLive_fromLive_throws() {
        Drop drop = newDrop();
        drop.goLive();

        assertThatThrownBy(drop::goLive)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void end_fromScheduled_throws() {
        Drop drop = newDrop();

        assertThatThrownBy(drop::end)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cancel_twice_isNoOp() {
        Drop drop = newDrop();

        drop.cancel();
        drop.cancel();

        assertThat(drop.getStatus()).isEqualTo(DropStatus.CANCELLED);
    }

    @Test
    void cancel_afterEnded_throws() {
        Drop drop = newDrop();
        drop.goLive();
        drop.end();

        assertThatThrownBy(drop::cancel)
                .isInstanceOf(IllegalStateException.class);
    }

    // --- Constructor validation ---

    @Test
    void constructor_endsBeforeStarts_throws() {
        assertThatThrownBy(() -> new Drop(new Product("A", "B", null, null), "X",
                new BigDecimal("10"), END, START, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_endsEqualsStarts_throws() {
        assertThatThrownBy(() -> new Drop(new Product("A", "B", null, null), "X",
                new BigDecimal("10"), START, START, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_endsOneSecondAfterStarts_succeeds() {
        Drop drop = new Drop(new Product("A", "B", null, null), "X",
                new BigDecimal("10"), START, START.plusSeconds(1), 2);

          assertThat(drop.getEndsAt()).isEqualTo(START.plusSeconds(1));
    }

    @Test
    void constructor_zeroPrice_throws() {
        assertThatThrownBy(() -> new Drop(new Product("A", "B", null, null), "X",
                BigDecimal.ZERO, START, END, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("price must be > 0");
    }
}
