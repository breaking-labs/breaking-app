package labs.breaking.app.context;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class CustomerContextCacheTest {

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-04T10:00:00Z"));
    private final CustomerContextCache cache = new CustomerContextCache(new CustomerDirectory(),
            new ContextProperties(Duration.ofMinutes(20)), clock);

    @Test
    void servesCachedContextWithinTtl() {
        CustomerContext first = cache.get("c-1");
        clock.advance(Duration.ofMinutes(5));

        assertThat(cache.get("c-1")).isSameAs(first);
    }

    @Test
    void refreshedContextIsCompleteAfterTtl() {
        cache.get("c-1");
        clock.advance(Duration.ofMinutes(21));

        CustomerContext refreshed = cache.get("c-1");

        assertThat(refreshed.customerId()).isEqualTo("c-1");
        assertThat(refreshed.openOrders()).isNotNegative();
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
