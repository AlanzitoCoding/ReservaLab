package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;
import br.edu.ifba.inf008.interfaces.IUIController;
import br.edu.ifba.inf008.plugins.ui.LabOpsViewController;
import br.edu.ifba.inf008.plugins.ui.ReservationListViewController;

public class LabOperationsPlugin implements IPlugin {
    public boolean init() {
        IUIController uiController = ICore.getInstance().getUIController();
        uiController.createTab("Consultar e cancelar", new ReservationListViewController().createView());
        uiController.createTab("Manutenção", new LabOpsViewController().createView());
        return true;
    }
}