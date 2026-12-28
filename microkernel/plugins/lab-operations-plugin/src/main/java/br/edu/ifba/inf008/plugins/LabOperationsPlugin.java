package br.edu.ifba.inf008.plugins;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IPlugin;
import br.edu.ifba.inf008.interfaces.IUIController;
import javafx.scene.shape.Rectangle;
import javafx.scene.paint.Color;


public class LabOperationsPlugin implements IPlugin{
    public boolean init() {
        IUIController uiController = ICore.getInstance().getUIController();

        uiController.createTab("new tab 2", new Rectangle(200,300, Color.LIGHTSTEELBLUE));

        return true;
    }
}