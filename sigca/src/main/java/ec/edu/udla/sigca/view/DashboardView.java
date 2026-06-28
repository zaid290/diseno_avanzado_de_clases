package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.ZonaRepository;
import ec.edu.udla.sigca.service.MonitoreoService;
import ec.edu.udla.sigca.service.ReporteService;

import java.io.ByteArrayInputStream;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Route(value = "", layout = MainLayout.class)
@PageTitle("SIGCA - Monitoreo")
public class DashboardView extends VerticalLayout {

    private final MonitoreoService monitoreoService;
    private final ReporteService reporteService;

    private record FilaMonitoreo(Zona zona, RegistroContaminacion actual) {}

    public DashboardView(ZonaRepository zonaRepository,
                         MonitoreoService monitoreoService,
                         ReporteService reporteService) {
        this.monitoreoService = monitoreoService;
        this.reporteService = reporteService;

        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");

        // ----- Encabezado -----
        H2 titulo = new H2("Monitoreo de calidad del aire");
        titulo.getStyle().set("margin", "0").set("color", "#0d47a1");
        Paragraph sub = new Paragraph("Nivel actual por zona frente a los limites OMS. "
                + "Verde: dentro del limite. Rojo: lo supera.");
        sub.getStyle().set("margin-top", "4px").set("color", "#546e7a");
        add(titulo, sub);

        // Datos
        List<FilaMonitoreo> filas = zonaRepository.findAll().stream()
                .map(z -> new FilaMonitoreo(z, monitoreoService.nivelActual(z.getId())))
                .toList();

        long enAlerta = filas.stream()
                .filter(f -> monitoreoService.superaAlgunLimite(f.actual()))
                .count();
        long normales = filas.size() - enAlerta;

        // Fecha de la medicion mas reciente del sistema
        String ultima = filas.stream()
                .map(FilaMonitoreo::actual)
                .filter(Objects::nonNull)
                .map(RegistroContaminacion::getFechaHora)
                .max(Comparator.naturalOrder())
                .map(d -> d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .orElse("sin datos");
        Span actualizado = new Span("Ultima medicion registrada: " + ultima);
        actualizado.getStyle().set("color", "#78909c").set("font-size", "0.85em");
        add(actualizado);

        // ----- Tarjetas KPI -----
        FlexLayout tarjetas = new FlexLayout(
                tarjeta(VaadinIcon.MAP_MARKER, "Zonas monitoreadas",
                        String.valueOf(filas.size()), "#1565c0"),
                tarjeta(VaadinIcon.WARNING, "En alerta",
                        String.valueOf(enAlerta), "#c62828"),
                tarjeta(VaadinIcon.CHECK_CIRCLE, "Normales",
                        String.valueOf(normales), "#2e7d32")
        );
        tarjetas.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        tarjetas.setWidthFull();
        tarjetas.getStyle().set("gap", "16px");
        add(tarjetas);

        // ----- Barra de accion: descarga -----
        add(crearBotonDescarga());

        // ----- Tabla -----
        Grid<FilaMonitoreo> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.addColumn(fila -> fila.zona().getNombre())
                .setHeader("Zona").setAutoWidth(true).setSortable(true);
        grid.addColumn(new ComponentRenderer<>(fila -> celda(fila, Contaminante.CO2)))
                .setHeader("CO2 (max " + (int) Contaminante.CO2.getLimiteOMS() + " ppm)")
                .setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(Comparator.comparingDouble(f -> valorDe(f, Contaminante.CO2)));
        grid.addColumn(new ComponentRenderer<>(fila -> celda(fila, Contaminante.SO2)))
                .setHeader("SO2 (max " + (int) Contaminante.SO2.getLimiteOMS() + ")")
                .setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(Comparator.comparingDouble(f -> valorDe(f, Contaminante.SO2)));
        grid.addColumn(new ComponentRenderer<>(fila -> celda(fila, Contaminante.NO2)))
                .setHeader("NO2 (max " + (int) Contaminante.NO2.getLimiteOMS() + ")")
                .setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(Comparator.comparingDouble(f -> valorDe(f, Contaminante.NO2)));
        grid.addColumn(new ComponentRenderer<>(fila -> celda(fila, Contaminante.PM25)))
                .setHeader("PM2.5 (max " + (int) Contaminante.PM25.getLimiteOMS() + ")")
                .setTextAlign(ColumnTextAlign.CENTER)
                .setComparator(Comparator.comparingDouble(f -> valorDe(f, Contaminante.PM25)));
        grid.addColumn(new ComponentRenderer<>(this::estado))
                .setHeader("Estado").setTextAlign(ColumnTextAlign.CENTER);
        grid.setItems(filas);
        grid.setAllRowsVisible(true);

        // Clic en una zona -> ver su detalle
        grid.addItemClickListener(e ->
                UI.getCurrent().navigate(DetalleZonaView.class, e.getItem().zona().getId()));
        grid.getStyle().set("cursor", "pointer");

        Paragraph ayuda = new Paragraph("Haz clic en una zona para ver su detalle y tendencia.");
        ayuda.getStyle().set("color", "#90a4ae").set("font-size", "0.85em").set("margin", "0");
        add(ayuda);

        VerticalLayout tarjetaTabla = new VerticalLayout(grid);
        tarjetaTabla.setPadding(false);
        tarjetaTabla.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)")
                .set("padding", "8px");
        tarjetaTabla.setWidthFull();
        add(tarjetaTabla);
    }

    /** Tarjeta KPI con icono, valor grande y etiqueta. */
    private Component tarjeta(VaadinIcon icono, String etiqueta, String valor, String color) {
        Span ico = new Span(icono.create());
        ico.getStyle().set("color", color).set("font-size", "1.4em");

        Span num = new Span(valor);
        num.getStyle().set("font-size", "2em").set("font-weight", "800").set("color", color);

        Span lbl = new Span(etiqueta);
        lbl.getStyle().set("color", "#607d8b").set("font-size", "0.9em");

        VerticalLayout card = new VerticalLayout(ico, num, lbl);
        card.setPadding(false);
        card.setSpacing(false);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)")
                .set("padding", "16px 20px")
                .set("box-sizing", "border-box")
                .set("flex", "1 1 200px")
                .set("border-left", "5px solid " + color);
        return card;
    }

    private Anchor crearBotonDescarga() {
        StreamResource recurso = new StreamResource(
                "reporte_contaminacion.csv",
                () -> new ByteArrayInputStream(reporteService.exportarTodas()));
        Anchor descarga = new Anchor(recurso, "");
        descarga.getElement().setAttribute("download", true);

        HorizontalLayout contenido = new HorizontalLayout(
                VaadinIcon.DOWNLOAD.create(), new Span("Descargar reporte CSV"));
        contenido.setSpacing(true);
        contenido.getStyle().set("align-items", "center");
        descarga.add(contenido);

        descarga.getStyle()
                .set("background", "#2e7d32")
                .set("color", "#ffffff")
                .set("padding", "8px 18px")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("text-decoration", "none")
                .set("width", "fit-content");
        return descarga;
    }

    /** Valor del contaminante en la fila (0 si no hay datos), para ordenar. */
    private double valorDe(FilaMonitoreo fila, Contaminante c) {
        return fila.actual() != null ? fila.actual().valorDe(c) : 0.0;
    }

    private Span celda(FilaMonitoreo fila, Contaminante c) {
        if (fila.actual() == null) {
            return new Span("\u2014");
        }
        double valor = fila.actual().valorDe(c);
        boolean supera = monitoreoService.superaLimite(fila.actual(), c);
        Span span = new Span(String.format("%.1f", valor));
        span.getStyle()
                .set("padding", "3px 12px").set("border-radius", "10px")
                .set("font-weight", "600")
                .set("color", supera ? "#b71c1c" : "#1b5e20")
                .set("background-color", supera ? "#ffcdd2" : "#c8e6c9");
        return span;
    }

    private Span estado(FilaMonitoreo fila) {
        if (fila.actual() == null) {
            return etiqueta("SIN DATOS", "#616161", "#e0e0e0");
        }
        boolean alerta = monitoreoService.superaAlgunLimite(fila.actual());
        return alerta
                ? etiqueta("ALERTA", "#ffffff", "#c62828")
                : etiqueta("NORMAL", "#ffffff", "#2e7d32");
    }

    private Span etiqueta(String texto, String colorTexto, String colorFondo) {
        Span span = new Span(texto);
        span.getStyle()
                .set("padding", "4px 14px").set("border-radius", "12px")
                .set("font-weight", "700").set("font-size", "0.82em")
                .set("color", colorTexto).set("background-color", colorFondo);
        return span;
    }
}
