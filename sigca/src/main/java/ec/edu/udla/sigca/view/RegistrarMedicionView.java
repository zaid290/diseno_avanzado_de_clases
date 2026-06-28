package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datetimepicker.DateTimePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import ec.edu.udla.sigca.model.DatosClimaticos;
import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.RegistroRepository;
import ec.edu.udla.sigca.repository.ZonaRepository;

import java.time.LocalDateTime;

/**
 * REQUERIMIENTO 6 (parte) - Ingreso manual de mediciones.
 * Formulario para registrar una medicion en una zona, con fecha elegible.
 */
@Route(value = "registrar", layout = MainLayout.class)
@PageTitle("SIGCA - Registrar medicion")
public class RegistrarMedicionView extends VerticalLayout {

    private final RegistroRepository registroRepository;

    private final ComboBox<Zona> zona = new ComboBox<>("Zona");
    private final DateTimePicker fecha = new DateTimePicker("Fecha y hora");
    private final NumberField co2 = new NumberField("CO2 (ppm)");
    private final NumberField so2 = new NumberField("SO2 (ug/m3)");
    private final NumberField no2 = new NumberField("NO2 (ug/m3)");
    private final NumberField pm25 = new NumberField("PM2.5 (ug/m3)");
    private final NumberField temperatura = new NumberField("Temperatura (C)");
    private final NumberField viento = new NumberField("Viento (km/h)");
    private final NumberField humedad = new NumberField("Humedad (%)");

    public RegistrarMedicionView(ZonaRepository zonaRepository,
                                 RegistroRepository registroRepository) {
        this.registroRepository = registroRepository;

        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");

        H2 titulo = new H2("Registrar medicion");
        titulo.getStyle().set("margin", "0").set("color", "#0d47a1");
        Paragraph sub = new Paragraph("Ingresa una medicion de contaminacion para una zona.");
        sub.getStyle().set("margin-top", "4px").set("color", "#546e7a");
        add(titulo, sub);

        zona.setItems(zonaRepository.findAll());
        zona.setItemLabelGenerator(Zona::getNombre);
        zona.setWidthFull();

        fecha.setValue(LocalDateTime.now());

        // Mostrar el limite de referencia debajo de cada contaminante
        co2.setHelperText("Referencia ventilacion: "
                + (int) Contaminante.CO2.getLimiteOMS() + " ppm");
        so2.setHelperText("Limite OMS: "
                + (int) Contaminante.SO2.getLimiteOMS() + " ug/m3");
        no2.setHelperText("Limite OMS: "
                + (int) Contaminante.NO2.getLimiteOMS() + " ug/m3");
        pm25.setHelperText("Limite OMS: "
                + (int) Contaminante.PM25.getLimiteOMS() + " ug/m3");

        // Rangos validos (feedback visual inmediato)
        co2.setMin(0);    co2.setMax(5000);
        so2.setMin(0);    so2.setMax(1000);
        no2.setMin(0);    no2.setMax(1000);
        pm25.setMin(0);   pm25.setMax(1000);
        temperatura.setMin(-50); temperatura.setMax(60);
        viento.setMin(0); viento.setMax(200);
        humedad.setMin(0); humedad.setMax(100);

        FormLayout form = new FormLayout(
                zona, fecha, co2, so2, no2, pm25, temperatura, viento, humedad);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 3));

        Button guardar = new Button("Guardar medicion", e -> guardar());
        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button limpiar = new Button("Limpiar", e -> limpiar());

        VerticalLayout tarjeta = new VerticalLayout(form, guardar, limpiar);
        tarjeta.setPadding(true);
        tarjeta.getStyle()
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)");
        tarjeta.setMaxWidth("900px");
        add(tarjeta);
    }

    private void guardar() {
        if (zona.isEmpty()) {
            aviso("Selecciona una zona.", true);
            return;
        }
        if (fecha.isEmpty()) {
            aviso("Indica la fecha y hora.", true);
            return;
        }
        if (fecha.getValue().isAfter(LocalDateTime.now())) {
            aviso("La fecha no puede ser futura.", true);
            return;
        }

        // Validacion de rangos
        String error = primerError();
        if (error != null) {
            aviso(error, true);
            return;
        }

        DatosClimaticos clima = new DatosClimaticos(
                v(temperatura), v(viento), v(humedad));

        RegistroContaminacion registro = new RegistroContaminacion(
                zona.getValue().getId(),
                fecha.getValue(),
                v(co2), v(so2), v(no2), v(pm25),
                clima);

        registroRepository.save(registro);
        aviso("Medicion guardada para " + zona.getValue().getNombre(), false);
        limpiarCampos();
    }

    /** Devuelve el primer mensaje de error de rango, o null si todo es valido. */
    private String primerError() {
        String e;
        if ((e = rango(co2, "CO2", 0, 5000)) != null) return e;
        if ((e = rango(so2, "SO2", 0, 1000)) != null) return e;
        if ((e = rango(no2, "NO2", 0, 1000)) != null) return e;
        if ((e = rango(pm25, "PM2.5", 0, 1000)) != null) return e;
        if ((e = rango(temperatura, "Temperatura", -50, 60)) != null) return e;
        if ((e = rango(viento, "Viento", 0, 200)) != null) return e;
        if ((e = rango(humedad, "Humedad", 0, 100)) != null) return e;
        return null;
    }

    /** Valida que el campo este entre min y max; devuelve mensaje de error o null. */
    private String rango(NumberField campo, String nombre, double min, double max) {
        double valor = v(campo);
        if (valor < min || valor > max) {
            return nombre + " debe estar entre " + (int) min + " y " + (int) max + ".";
        }
        return null;
    }

    /** Lee el valor de un NumberField, 0 si esta vacio. */
    private double v(NumberField campo) {
        Double valor = campo.getValue();
        return valor != null ? valor : 0.0;
    }

    private void limpiar() {
        zona.clear();
        fecha.setValue(LocalDateTime.now());
        limpiarCampos();
    }

    private void limpiarCampos() {
        co2.clear(); so2.clear(); no2.clear(); pm25.clear();
        temperatura.clear(); viento.clear(); humedad.clear();
    }

    private void aviso(String texto, boolean error) {
        Notification n = Notification.show(texto, 3000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }
}
