/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import br.edu.ifba.inf008.interfaces.exceptions.InvalidPeriodException;

import java.time.Instant;

public class TimeInterval {
    private Instant start;
    private Instant end;

    public TimeInterval() {}

    public TimeInterval(Instant start, Instant end){
        try{
            validatePeriod(start, end);
            this.start = start;
            this.end = end;
        }
        catch(InvalidPeriodException ex){
            throw new InvalidPeriodException(ex.getMessage());
        }
    }

    private void validatePeriod(Instant start, Instant end) throws InvalidPeriodException{
        if(start.isBefore(Instant.now())
            || end.isBefore(start))
            throw new InvalidPeriodException("Invalid period!");
    }
}
