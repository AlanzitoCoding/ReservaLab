package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;
import br.edu.ifba.inf008.interfaces.IUIController;
import br.edu.ifba.inf008.plugins.ui.LabOpsViewController;

public class LabOperationsPlugin implements IPlugin {
    public boolean init() {
        IUIController uiController = ICore.getInstance().getUIController();
        uiController.createTab("Manutenção", new LabOpsViewController().createView());
        return true;
    }
}