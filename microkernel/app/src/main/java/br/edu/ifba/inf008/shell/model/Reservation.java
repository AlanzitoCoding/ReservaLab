/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.model;

import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.ReservationStatus;
import br.edu.ifba.inf008.interfaces.TimeInterval;

import java.time.LocalDateTime;

public class Reservation implements IOccupancy {
    private long id;
    private long requesterId;
    private long unitId;
    private TimeInterval interval;
    private ReservationStatus status;

    public Reservation(){ }

    public Reservation(long id, long requesterId, long unitId,
       TimeInterval interval, ReservationStatus status){
        this.id = id;
        this.requesterId = requesterId;
        this.unitId = unitId;
        this.interval = interval;
        this.status = status;
    }

    public boolean blocks(TimeInterval requestedPeriod){
        if(requestedPeriod == null)
            return false;
        if(requestedPeriod.validatePeriod())
            return false;


        return true;
    }
}
