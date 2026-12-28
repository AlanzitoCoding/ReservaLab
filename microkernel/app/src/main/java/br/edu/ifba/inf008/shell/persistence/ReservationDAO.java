package br.edu.ifba.inf008.shell.persistence;

import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.shell.model.EquipmentType;
import br.edu.ifba.inf008.shell.model.EquipmentUnit;
import br.edu.ifba.inf008.shell.model.Requester;
import br.edu.ifba.inf008.shell.model.Reservation;

import java.util.List;

public interface ReservationDAO {
    List<Reservation> checkAvailability(EquipmentType type, TimeInterval interval);
    Reservation reserveUnit(Requester requester, EquipmentUnit unit, TimeInterval interval);
    List<Reservation> getAllReservationsByRequesterId(int id);
    void cancelReservation(Reservation reservation);
}
