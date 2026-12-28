/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.model;

import br.edu.ifba.inf008.interfaces.IOccupancy;
import br.edu.ifba.inf008.interfaces.TimeInterval;

public class MaintenanceBlock implements IOccupancy {
    public boolean blocks(TimeInterval requestedPeriod){
        return true;
    }
}
