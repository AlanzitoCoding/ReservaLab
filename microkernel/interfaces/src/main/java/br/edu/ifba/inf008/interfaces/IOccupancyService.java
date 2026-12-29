/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

import java.util.List;

public interface IOccupancyService {
    List<IOccupancy> findOccupancies(Long unitId, TimeInterval period);
}
