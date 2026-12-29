package br.edu.ifba.inf008.plugins.ui;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;

import br.edu.ifba.inf008.interfaces.ICore;
import br.edu.ifba.inf008.interfaces.ILabOperationsService;
import br.edu.ifba.inf008.interfaces.TimeInterval;
import br.edu.ifba.inf008.interfaces.exceptions.ConflictException;
import br.edu.ifba.inf008.interfaces.exceptions.DomainException;
import br.edu.ifba.inf008.interfaces.exceptions.InvalidPeriodException;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class LabOpsViewController {
    private static final ZoneId ZONE = ZoneId.of("America/Bahia");

    private final ILabOperationsService labOps = ICore.getInstance().getLabOperationsService();

    private final TextField assetTag = new TextField();
    private final DatePicker startDate = new DatePicker();
    private final TextField startTime = new TextField();
    private final DatePicker endDate = new DatePicker();
    private final TextField endTime = new TextField();
    private final TextField reason = new TextField();

    public Node createView() {
        startTime.setPromptText("14:00");
        endTime.setPromptText("16:00");

        Button button = new Button("Bloquear para manutenção");
        button.setOnAction(e -> block());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, new Label("Código da unidade"), assetTag);
        grid.addRow(1, new Label("Início"), startDate, startTime);
        grid.addRow(2, new Label("Fim"), endDate, endTime);
        grid.addRow(3, new Label("Motivo"), reason);
        grid.add(button, 1, 4);
        return grid;
    }

    private void block() {
        try {
            String unit = assetTag.getText().strip();
            ZonedDateTime start = read(startDate, startTime);
            ZonedDateTime end = read(endDate, endTime);
            String text = reason.getText().strip();

            if (!start.isAfter(ZonedDateTime.now(ZONE))) {
                show("O início deve ser um horário futuro.");
            } else if (!start.isBefore(end)) {
                show("O início deve ser anterior ao fim.");
            } else if (text.isEmpty() || text.length() > 255) {
                show("Informe um motivo com até 255 caracteres.");
            } else {
                labOps.blockUnit(unit, text, new TimeInterval(start.toInstant(), end.toInstant()));
                reason.clear();
                show("Unidade " + unit + " bloqueada para manutenção.");
            }
        } catch (ConflictException e) {
            show("A unidade já tem reserva ou manutenção nesse período.");
        } catch (InvalidPeriodException e) {
            show("Período inválido: o início deve ser futuro e anterior ao fim.");
        } catch (DomainException e) {
            show("Não foi possível bloquear. Confira o código da unidade.");
        } catch (DateTimeParseException e) {
            show("Use o horário no formato HH:mm.");
        } catch (IllegalStateException e) {
            show(e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace();
            show("Não foi possível concluir. Verifique o banco de dados.");
        }
    }

    private ZonedDateTime read(DatePicker date, TextField time) {
        if (date.getValue() == null) {
            throw new IllegalStateException("Escolha as datas de início e fim.");
        }
        return LocalDateTime.of(date.getValue(), LocalTime.parse(time.getText().strip())).atZone(ZONE);
    }

    private void show(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }
}