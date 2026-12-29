/* Louvado seja o Senhor */

package br.edu.ifba.inf008.interfaces;

public abstract class ICore
{
    public static ICore getInstance() {
        return instance;
    }

    public abstract IUIController getUIController();
    public abstract IDatabaseController getDatabaseController();
    public abstract IPluginController getPluginController();
    public abstract ILabOperationsService getLabOperationsService();
    public abstract IReservationService getReservationService();

    protected static ICore instance = null;
}
