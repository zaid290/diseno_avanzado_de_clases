package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import ec.edu.udla.sigca.model.Contaminante;
import ec.edu.udla.sigca.model.RegistroContaminacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.RegistroRepository;
import ec.edu.udla.sigca.repository.ZonaRepository;
import ec.edu.udla.sigca.service.MonitoreoService;
import ec.edu.udla.sigca.service.PrediccionService;
import ec.edu.udla.sigca.service.PromedioService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Detalle de una zona: tabla con actual / promedio 30d / prediccion 24h por
 * contaminante (req. 1, 4 y 2) y un grafico de tendencia de los ultimos 30 dias.
 * Se llega haciendo clic en una fila del dashboard.
 */
@Route(value = "detalle", layout = MainLayout.class)
@PageTitle("SIGCA - Detalle de zona")
public class DetalleZonaView extends VerticalLayout implements HasUrlParameter<String> {

    private final ZonaRepository zonaRepository;
    private final RegistroRepository registroRepository;
    private final MonitoreoService monitoreoService;
    private final PromedioService promedioService;
    private final PrediccionService prediccionService;

    /** Fila de la tabla de metricas: un contaminante con sus tres valores. */
    private record FilaMetrica(Contaminante c, double actual, double promedio, double prediccion) {}

    public DetalleZonaView(ZonaRepository zonaRepository,
                           RegistroRepository registroRepository,
                           MonitoreoService monitoreoService,
                           PromedioService promedioService,
                           PrediccionService prediccionService) {
        this.zonaRepository = zonaRepository;
        this.registroRepository = registroRepository;
        this.monitoreoService = monitoreoService;
        this.promedioService = promedioService;
        this.prediccionService = prediccionService;

        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");
    }

    @Override
    public void setParameter(BeforeEvent event, String zonaId) {
        removeAll();
        construir(zonaId);
    }

    private void construir(String zonaId) {
        Optional<Zona> opt = zonaRepository.findById(zonaId);
        if (opt.isEmpty()) {
            add(new H2("Zona no encontrada"));
            return;
        }
        Zona zona = opt.get();

        H2 titulo = new H2("Zona: " + zona.getNombre());
        titulo.getStyle().set("margin", "0").set("color", "#0d47a1");
        add(titulo);

        RegistroContaminacion actual = monitoreoService.nivelActual(zonaId);
        RegistroContaminacion prediccion = prediccionService.predecir24h(zonaId);

        // ----- Tabla de metricas -----
        List<FilaMetrica> filas = new ArrayList<>();
        for (Contaminante c : Contaminante.values()) {
            filas.add(new FilaMetrica(
                    c,
                    actual != null ? actual.valorDe(c) : 0.0,
                    promedioService.promedio30dias(zonaId, c),
                    prediccion != null ? prediccion.valorDe(c) : 0.0));
        }

        Grid<FilaMetrica> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.addColumn(f -> f.c().getEtiqueta()).setHeader("Contaminante").setAutoWidth(true);
        grid.addColumn(new com.vaadin.flow.data.renderer.ComponentRenderer<>(
                f -> valor(f.actual(), f.c()))).setHeader("Actual").setAutoWidth(true);
        grid.addColumn(f -> String.format("%.1f", f.promedio()))
                .setHeader("Promedio 30 dias").setAutoWidth(true);
        grid.addColumn(new com.vaadin.flow.data.renderer.ComponentRenderer<>(
                f -> valor(f.prediccion(), f.c()))).setHeader("Prediccion 24h").setAutoWidth(true);
        grid.addColumn(f -> String.format("%.1f %s", f.c().getLimiteOMS(), f.c().getUnidad()))
                .setHeader("Limite OMS").setAutoWidth(true);
        grid.setItems(filas);
        grid.setAllRowsVisible(true);
        add(envolver(grid));

        // ----- Grafico de tendencia -----
        H2 tituloGraf = new H2("Tendencia de 30 dias (proporcion del limite OMS)");
        tituloGraf.getStyle().set("font-size", "1.1em").set("color", "#37474f").set("margin-top", "10px");
        add(tituloGraf);
        add(new Paragraph("Cada linea es el valor dividido por su limite OMS. "
                + "La linea punteada marca el limite (1.0): por encima = excede."));

        List<RegistroContaminacion> historico =
                registroRepository.findByZonaIdOrderByFechaHoraDesc(zonaId);
        // invertir a orden ascendente (mas antiguo primero) para el eje temporal
        List<RegistroContaminacion> asc = new ArrayList<>(historico);
        java.util.Collections.reverse(asc);

        if (asc.size() < 2) {
            add(new Paragraph("No hay suficientes datos para graficar."));
        } else {
            add(envolver(graficoTendencia(asc)));
            add(leyenda());
        }
    }

    private Span valor(double v, Contaminante c) {
        boolean supera = v > c.getLimiteOMS();
        Span span = new Span(String.format("%.1f", v));
        span.getStyle()
                .set("padding", "3px 12px").set("border-radius", "10px").set("font-weight", "600")
                .set("color", supera ? "#b71c1c" : "#1b5e20")
                .set("background-color", supera ? "#ffcdd2" : "#c8e6c9");
        return span;
    }

    /** Genera un grafico SVG de lineas con la proporcion valor/limite por contaminante. */
    private Component graficoTendencia(List<RegistroContaminacion> asc) {
        int w = 900, h = 320;
        int left = 45, right = 20, top = 20, bottom = 30;
        int plotW = w - left - right;
        int plotH = h - top - bottom;
        int n = asc.size();

        // Escala Y: maximo entre 1.5 y el ratio mas alto observado
        double maxRatio = 1.5;
        for (RegistroContaminacion r : asc) {
            for (Contaminante c : Contaminante.values()) {
                maxRatio = Math.max(maxRatio, r.valorDe(c) / c.getLimiteOMS());
            }
        }
        final double yMax = Math.ceil(maxRatio * 10) / 10.0;

        StringBuilder svg = new StringBuilder();
        svg.append(String.format(Locale.US,
                "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 %d %d' width='100%%'>", w, h));
        svg.append("<rect width='").append(w).append("' height='").append(h)
                .append("' fill='white'/>");

        // Eje Y: lineas de referencia en 0, 0.5, 1.0, ...
        for (double ratio = 0; ratio <= yMax + 0.001; ratio += 0.5) {
            double y = top + plotH * (1 - ratio / yMax);
            String dash = (Math.abs(ratio - 1.0) < 0.001) ? "stroke-dasharray='6,4' stroke='#b71c1c'" : "stroke='#e0e0e0'";
            svg.append(String.format(Locale.US,
                    "<line x1='%d' y1='%.1f' x2='%d' y2='%.1f' %s/>", left, y, w - right, y, dash));
            svg.append(String.format(Locale.US,
                    "<text x='%d' y='%.1f' font-size='11' fill='#607d8b' text-anchor='end'>%.1f</text>",
                    left - 6, y + 3, ratio));
        }

        // Una polilinea por contaminante
        String[] colores = {"#1565c0", "#6a1b9a", "#ef6c00", "#c62828"};
        Contaminante[] cs = Contaminante.values();
        for (int k = 0; k < cs.length; k++) {
            Contaminante c = cs[k];
            StringBuilder puntos = new StringBuilder();
            for (int i = 0; i < n; i++) {
                double ratio = asc.get(i).valorDe(c) / c.getLimiteOMS();
                double x = left + (n == 1 ? 0 : plotW * (double) i / (n - 1));
                double y = top + plotH * (1 - ratio / yMax);
                puntos.append(String.format(Locale.US, "%.1f,%.1f ", x, y));
            }
            svg.append(String.format(
                    "<polyline fill='none' stroke='%s' stroke-width='2' points='%s'/>",
                    colores[k], puntos.toString().trim()));
        }

        // Etiquetas de eje X (inicio y fin)
        svg.append(String.format(Locale.US,
                "<text x='%d' y='%d' font-size='11' fill='#607d8b'>hace %d dias</text>",
                left, h - 8, n));
        svg.append(String.format(Locale.US,
                "<text x='%d' y='%d' font-size='11' fill='#607d8b' text-anchor='end'>hoy</text>",
                w - right, h - 8));

        svg.append("</svg>");
        return new Html(svg.toString());
    }

    private Component leyenda() {
        String[] nombres = {"CO2", "SO2", "NO2", "PM2.5"};
        String[] colores = {"#1565c0", "#6a1b9a", "#ef6c00", "#c62828"};
        VerticalLayout fila = new VerticalLayout();
        fila.setPadding(false);
        fila.getStyle().set("flex-direction", "row").set("gap", "18px").set("flex-wrap", "wrap");
        for (int i = 0; i < nombres.length; i++) {
            Span punto = new Span("\u25CF " + nombres[i]);
            punto.getStyle().set("color", colores[i]).set("font-weight", "600");
            fila.add(punto);
        }
        return fila;
    }

    private Component envolver(Component c) {
        VerticalLayout box = new VerticalLayout(c);
        box.setPadding(false);
        box.getStyle()
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)").set("padding", "12px");
        box.setWidthFull();
        return box;
    }
}
