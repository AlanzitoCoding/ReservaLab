/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import br.edu.ifba.inf008.interfaces.exceptions.InvalidPeriodException;
import java.time.Instant;
import java.util.Objects;

public record TimeInterval (Instant startAt, Instant endAt) {

    public TimeInterval {
        Objects.requireNonNull(startAt, "startAt must not be null");
        Objects.requireNonNull(endAt, "endAt must not be null");
        if (!startAt.isBefore(endAt)) {
            throw new InvalidPeriodException("startAt must be before endAt.");
        }
    }

    public Instant startAt(){
        return startAt;
    }

    public Instant endAt(){
        return endAt;
    }

    public static TimeInterval of(Instant startAt, Instant endAt) {
        return new TimeInterval(startAt, endAt);
    }

    public static TimeInterval futureOf(Instant startAt, Instant endAt, Instant referenceNow) {
        TimeInterval interval = new TimeInterval(startAt, endAt);
        Instant now = Objects.requireNonNull(referenceNow, "referenceNow must not be null");
        if (!interval.startAt.isAfter(now)) {
            throw new InvalidPeriodException("startAt must be in the future.");
        }
        return interval;
    }

    public boolean overlaps(TimeInterval other) {
        Objects.requireNonNull(other, "other must not be null");
        return this.startAt.isBefore(other.endAt) && other.startAt.isBefore(this.endAt);
    }
}
