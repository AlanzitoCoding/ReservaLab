/* Louvado seja o Senhor */

package br.edu.ifba.inf008.plugins.ui;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.IReservationService;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.interfaces.exceptions.ConflictException;
import br.edu.ifba.inf008.interfaces.exceptions.DomainException;
import br.edu.ifba.inf008.interfaces.exceptions.InvalidPeriodException;
import br.edu.ifba.inf008.interfaces.records.EquipmentTypeView;
import br.edu.ifba.inf008.interfaces.records.EquipmentUnitView;
import br.edu.ifba.inf008.interfaces.records.RequesterView;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.function.Function;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

public class ReservationsViewController {
    private static final ZoneId ZONE = ZoneId.of("America/Bahia");

    private final IReservationService service = ICore.getInstance().getReservationService();

    private final ComboBox<RequesterView> requester = new ComboBox<>();
    private final ComboBox<EquipmentTypeView> type = new ComboBox<>();
    private final DatePicker startDate = new DatePicker();
    private final TextField startTime = new TextField();
    private final DatePicker endDate = new DatePicker();
    private final TextField endTime = new TextField();
    private final ListView<EquipmentUnitView> units = new ListView<>();

    private TimeInterval searchedPeriod;

    public Node createView() {
        startTime.setPromptText("14:00");
        endTime.setPromptText("16:00");

        requester.getItems().setAll(service.listRequesters());
        requester.setConverter(converter(RequesterView::displayName));
        type.getItems().setAll(service.listEquipmentTypes());
        type.setConverter(converter(EquipmentTypeView::name));

        units.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(EquipmentUnitView unit, boolean empty) {
                super.updateItem(unit, empty);
                setText(empty || unit == null ? null : unit.assetTag());
            }
        });

        // Se a busca mudar, a lista antiga deixa de valer
        type.valueProperty().addListener((o, a, b) -> units.getItems().clear());
        startDate.valueProperty().addListener((o, a, b) -> units.getItems().clear());
        endDate.valueProperty().addListener((o, a, b) -> units.getItems().clear());
        startTime.textProperty().addListener((o, a, b) -> units.getItems().clear());
        endTime.textProperty().addListener((o, a, b) -> units.getItems().clear());

        Button search = new Button("Buscar disponíveis");
        search.setOnAction(e -> run(this::search));
        Button reserve = new Button("Reservar");
        reserve.setOnAction(e -> run(this::reserve));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Solicitante"), requester);
        grid.addRow(1, new Label("Tipo"), type);
        grid.addRow(2, new Label("Início"), startDate, startTime);
        grid.addRow(3, new Label("Fim"), endDate, endTime);
        grid.add(search, 1, 4);
        grid.add(units, 0, 5, 3, 1);
        grid.add(reserve, 1, 6);
        return grid;
    }

    private void search() {
        units.getItems().clear();
        if (type.getValue() == null) {
            show("Escolha o tipo de equipamento.");
            return;
        }
        searchedPeriod = new TimeInterval(read(startDate, startTime), read(endDate, endTime));
        units.getItems().setAll(service.listAvailableUnits(type.getValue().id(), searchedPeriod));
        if (units.getItems().isEmpty()) {
            show("Nenhuma unidade disponível nesse período.");
        }
    }

    private void reserve() {
        EquipmentUnitView unit = units.getSelectionModel().getSelectedItem();
        if (requester.getValue() == null || unit == null) {
            show("Escolha o solicitante e uma unidade da lista.");
            return;
        }
        service.reserve(requester.getValue().id(), unit.id(), searchedPeriod);
        units.getItems().clear();
        show("Reserva confirmada para " + unit.assetTag() + ".");
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (ConflictException e) {
            units.getItems().clear();
            show("A unidade não está mais disponível. Busque novamente.");
        } catch (InvalidPeriodException e) {
            show("Período inválido: o início deve ser anterior ao fim e, para reservar, estar no futuro.");
        } catch (DateTimeParseException e) {
            show("Use o horário no formato HH:mm.");
        } catch (IllegalStateException | DomainException e) {
            show(e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            show("Não foi possível concluir. Verifique o banco de dados.");
        }
    }

    private Instant read(DatePicker date, TextField time) {
        if (date.getValue() == null) {
            throw new IllegalStateException("Escolha as datas de início e fim.");
        }
        return LocalDateTime.of(date.getValue(), LocalTime.parse(time.getText().strip()))
                .atZone(ZONE).toInstant();
    }

    private static <T> StringConverter<T> converter(Function<T, String> label) {
        return new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : label.apply(item);
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        };
    }

    private void show(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}