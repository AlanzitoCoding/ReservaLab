package br.edu.ifba.inf008.plugins.ui;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.ILabOperationsService;
import br.edu.ifba.inf008.interfaces.ReservationStatus;
import br.edu.ifba.inf008.interfaces.exceptions.DomainException;
import br.edu.ifba.inf008.interfaces.records.RequesterView;
import br.edu.ifba.inf008.interfaces.records.ReservationView;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class ReservationListViewController {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.of("America/Bahia"));

    private final ILabOperationsService labOps = ICore.getInstance().getLabOperationsService();

    private final ComboBox<RequesterView> requester = new ComboBox<>();
    private final TableView<ReservationView> table = new TableView<>();

    public Node createView() {
        requester.getItems().setAll(ICore.getInstance().getReservationService().listRequesters());
        requester.setConverter(new StringConverter<>() {
            @Override
            public String toString(RequesterView item) {
                return item == null ? "" : item.displayName();
            }

            @Override
            public RequesterView fromString(String text) {
                return null;
            }
        });
        requester.valueProperty().addListener((o, a, b) -> run(this::load));

        addColumn("Unidade", ReservationView::assetTag);
        addColumn("Início", r -> FORMAT.format(r.startAt()));
        addColumn("Fim", r -> FORMAT.format(r.endAt()));
        addColumn("Situação", r -> r.status() == ReservationStatus.CONFIRMED ? "Confirmada" : "Cancelada");

        Button refresh = new Button("Atualizar");
        refresh.setOnAction(e -> run(this::load));
        Button cancel = new Button("Cancelar reserva");
        cancel.setOnAction(e -> run(this::cancel));

        VBox box = new VBox(10,
                new HBox(10, new Label("Solicitante"), requester, refresh),
                table,
                cancel);
        box.setPadding(new Insets(20));
        return box;
    }

    private void addColumn(String title, Function<ReservationView, String> value) {
        TableColumn<ReservationView, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(value.apply(cell.getValue())));
        column.setPrefWidth(180);
        table.getColumns().add(column);
    }

    private void load() {
        table.getItems().clear();
        if (requester.getValue() != null) {
            table.getItems().setAll(labOps.listReservationsByRequester(requester.getValue().id()));
        }
    }

    private void cancel() {
        ReservationView selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            show("Selecione uma reserva na tabela.");
            return;
        }
        labOps.cancelReservation(selected.id(), Instant.now());
        load();
        show("Reserva cancelada.");
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (DomainException e) {
            show("Só é possível cancelar uma reserva confirmada que ainda não começou.");
        } catch (RuntimeException e) {
            e.printStackTrace();
            show("Não foi possível concluir. Verifique o banco de dados.");
        }
    }

    private void show(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}