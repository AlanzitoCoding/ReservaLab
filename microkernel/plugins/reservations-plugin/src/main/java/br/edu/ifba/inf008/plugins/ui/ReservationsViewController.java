package br.edu.ifba.inf008.plugins.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class ReservationsViewController {
    private final ComboBox<String> type = new ComboBox<>();
    private final DatePicker startDate = new DatePicker();
    private final TextField startTime = new TextField();
    private final DatePicker endDate = new DatePicker();
    private final TextField endTime = new TextField();
    private final ListView<String> units = new ListView<>();

    public Node createView() {
        startTime.setPromptText("14:00");
        endTime.setPromptText("16:00");

        Button search = new Button("Buscar disponíveis");
        Button reserve = new Button("Reservar");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Tipo"), type);
        grid.addRow(1, new Label("Início"), startDate, startTime);
        grid.addRow(2, new Label("Fim"), endDate, endTime);
        grid.add(search, 1, 3);
        grid.add(units, 0, 4, 3, 1); // ocupa 3 colunas
        grid.add(reserve, 1, 5);
        return grid;
    }
}