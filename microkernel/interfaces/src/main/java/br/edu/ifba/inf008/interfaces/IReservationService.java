package br.edu.ifba.inf008.interfaces;

public interface IReservationService {
    List<EquipmentType> listEquipmentTypes();
    List<EquipmentUnit> listAvailableUnits(Long equipmentTypeId, TimeInterval period);
}
