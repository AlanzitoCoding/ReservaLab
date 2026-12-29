/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import br.edu.ifba.inf008.interfaces.exceptions.InvalidPeriodException;

import java.time.Instant;

public class TimeInterval {
    private Instant startAt;
    private Instant endAt;

    public TimeInterval() {}

    public TimeInterval(Instant startsAt, Instant endsAt){
        try{
            validatePeriod(startsAt, endsAt);
            this.startAt = startsAt;
            this.endAt = endsAt;
        }
        catch(InvalidPeriodException ex){
            throw new InvalidPeriodException(ex.getMessage());
        }
    }

    public Instant startAt(){
        return startAt;
    }

    public Instant endAt(){
        return endAt;
    }

    public boolean overlaps(TimeInterval other){
        return startAt.isBefore(other.endAt) && other.startAt.isBefore(endAt);
    }

    private void validatePeriod(Instant start, Instant end) throws InvalidPeriodException{
        if(start.isBefore(Instant.now())
            || end.isBefore(start))
            throw new InvalidPeriodException("Invalid period!");
    }
}
