/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import java.time.Instant;

public class TimeInterval {
    private Instant start;
    private Instant end;

    public TimeInterval() {}

    public TimeInterval(Instant start, Instant end){
        this.start = start;
        this.end = end;
    }

    public boolean validatePeriod(){
        if(start.isBefore(Instant.now())
            || end.isBefore(start))
            return false;
        return true;
    }
}
