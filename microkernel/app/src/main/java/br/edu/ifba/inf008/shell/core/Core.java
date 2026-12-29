/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.core;

import br.edu.ifba.inf008.interfaces.*;
import br.edu.ifba.inf008.shell.service.LabOperationsService;
import br.edu.ifba.inf008.shell.service.OccupancyService;
import br.edu.ifba.inf008.shell.service.ReservationService;
import jakarta.persistence.EntityManagerFactory;

public class Core extends ICore {

    private final DatabaseController databaseController = new DatabaseController();
    private final IPluginController pluginController = new PluginController();

    private OccupancyService occupancyService;
    private ILabOperationsService labOperationsService;
    private IReservationService reservationService;

    private Core() {}

    public static boolean init() {
        if (instance != null) {
            System.out.println("Fatal error: core is already initialized!");
            System.exit(-1);
        }

        Core core = new Core();
        core.bootstrapServices();
        instance = core;

        UIController.launch(UIController.class);
        return true;
    }

    private void bootstrapServices() {
        databaseController.connect();
        EntityManagerFactory emf = databaseController.getEntityManagerFactory();

        this.occupancyService = new OccupancyService(emf);
        this.reservationService = new ReservationService(emf, this.occupancyService);
        this.labOperationsService = new LabOperationsService(emf, this.occupancyService);
    }

    @Override
    public IUIController getUIController() {
        return UIController.getInstance();
    }

    @Override
    public IDatabaseController getDatabaseController() {
        return databaseController;
    }

    @Override
    public IPluginController getPluginController() {
        return pluginController;
    }

    public OccupancyService getOccupancyService() {
        return occupancyService;
    }

    @Override
    public ILabOperationsService getLabOperationsService() {
        return labOperationsService;
    }

    @Override
    public IReservationService getReservationService() {
        return reservationService;
    }
}