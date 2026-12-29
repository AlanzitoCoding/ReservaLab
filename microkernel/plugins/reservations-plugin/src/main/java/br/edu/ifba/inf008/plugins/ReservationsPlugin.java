package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;
import br.edu.ifba.inf008.plugins.ui.ReservationsViewController;

public class ReservationsPlugin implements IPlugin {
    public boolean init() {
        ICore.getInstance().getUIController()
                .createTab("Reservas", new ReservationsViewController().createView());
        return true;
    }
}