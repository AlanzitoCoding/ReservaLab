/* Louvado seja o Senhor */

package br.edu.ifba.inf008.shell.core;

import br.edu.ifba.inf008.interfaces.*;

public class Core extends ICore
{
    private Core() {}

    public static boolean init() {
        if (instance != null) {
            System.out.println("Fatal error: core is already initialized!");
            System.exit(-1);
        }

        instance = new Core();
        UIController.launch(UIController.class);

        return true;
    }
    public IUIController getUIController() {
        return UIController.getInstance();
    }
    public IDatabaseController getDatabaseController() {
        return databaseController;
    }
    public IPluginController getPluginController() {
        return pluginController;
    }

    private IDatabaseController databaseController = new DatabaseController();
    private IPluginController pluginController = new PluginController();
}
