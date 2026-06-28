package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import ec.edu.udla.sigca.model.Alerta;
import ec.edu.udla.sigca.model.NivelAlerta;
import ec.edu.udla.sigca.model.Recomendacion;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.ZonaRepository;
import ec.edu.udla.sigca.service.AlertaService;
import ec.edu.udla.sigca.service.RecomendacionService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Route(value = "alertas", layout = MainLayout.class)
@PageTitle("SIGCA - Alertas")
public class AlertasView extends VerticalLayout {

    private record FilaAlerta(String zona, Alerta alerta) {}
    private record FilaRecomendacion(String zona, Recomendacion recomendacion) {}

    public AlertasView(ZonaRepository zonaRepository,
                       AlertaService alertaService,
                       RecomendacionService recomendacionService) {

        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");

        H2 titulo = new H2("Alertas y recomendaciones");
        titulo.getStyle().set("margin", "0").set("color", "#0d47a1");
        Paragraph sub = new Paragraph("Se generan cuando el nivel actual o el previsto a 24h "
                + "supera el limite OMS. Cada alerta deriva en una medida de mitigacion.");
        sub.getStyle().set("margin-top", "4px").set("color", "#546e7a");
        add(titulo, sub);

        // Datos
        Map<String, String> nombrePorId = new HashMap<>();
        List<Zona> zonas = zonaRepository.findAll();
        for (Zona z : zonas) {
            nombrePorId.put(z.getId(), z.getNombre());
        }
        List<Alerta> todas = new ArrayList<>();
        for (Zona z : zonas) {
            todas.addAll(alertaService.evaluar(z.getId()));
        }
        List<Recomendacion> recomendaciones = recomendacionService.generar(todas);

        long criticas = todas.stream().filter(a -> a.getNivel() == NivelAlerta.CRITICO).count();
        long precaucion = todas.size() - criticas;

        // ----- Tarjetas KPI -----
        FlexLayout tarjetas = new FlexLayout(
                tarjeta(VaadinIcon.BELL, "Alertas totales", String.valueOf(todas.size()), "#1565c0"),
                tarjeta(VaadinIcon.FIRE, "Criticas", String.valueOf(criticas), "#c62828"),
                tarjeta(VaadinIcon.EXCLAMATION, "Precaucion", String.valueOf(precaucion), "#ef6c00"),
                tarjeta(VaadinIcon.CLIPBOARD_CHECK, "Recomendaciones",
                        String.valueOf(recomendaciones.size()), "#2e7d32")
        );
        tarjetas.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        tarjetas.setWidthFull();
        tarjetas.getStyle().set("gap", "16px");
        add(tarjetas);

        // ----- Alertas -----
        add(seccion("Alertas preventivas"));
        if (todas.isEmpty()) {
            add(banner("No hay alertas activas. Todas las zonas estan dentro de los limites."));
        } else {
            List<FilaAlerta> filas = todas.stream()
                    .map(a -> new FilaAlerta(nombrePorId.get(a.getZonaId()), a))
                    .toList();
            Grid<FilaAlerta> g = new Grid<>();
            g.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
            g.addColumn(FilaAlerta::zona).setHeader("Zona").setAutoWidth(true);
            g.addColumn(new ComponentRenderer<>(f -> textoEnvuelto(f.alerta().getMensaje())))
                    .setHeader("Detalle").setFlexGrow(1);
            g.addColumn(new ComponentRenderer<>(this::badgeNivel))
                    .setHeader("Nivel").setTextAlign(ColumnTextAlign.CENTER).setAutoWidth(true);
            g.setItems(filas);
            g.setHeight("350px");
            add(envolver(g));
        }

        // ----- Recomendaciones -----
        add(seccion("Recomendaciones de mitigacion"));
        if (recomendaciones.isEmpty()) {
            add(banner("Sin recomendaciones: no hay contaminantes sobre el limite."));
        } else {
            List<FilaRecomendacion> filas = recomendaciones.stream()
                    .map(r -> new FilaRecomendacion(nombrePorId.get(r.getZonaId()), r))
                    .toList();
            Grid<FilaRecomendacion> g = new Grid<>();
            g.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
            g.addColumn(FilaRecomendacion::zona).setHeader("Zona").setAutoWidth(true);
            g.addColumn(f -> f.recomendacion().getMedida()).setHeader("Medida sugerida").setAutoWidth(true);
            g.addColumn(new ComponentRenderer<>(f -> textoEnvuelto(f.recomendacion().getJustificacion())))
                    .setHeader("Justificacion").setFlexGrow(2);
            g.setItems(filas);
            g.setHeight("320px");
            add(envolver(g));
        }
    }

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
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)")
                .set("padding", "16px 20px")
                .set("box-sizing", "border-box")
                .set("flex", "1 1 180px")
                .set("border-left", "5px solid " + color);
        return card;
    }

    private Component envolver(Component c) {
        VerticalLayout box = new VerticalLayout(c);
        box.setPadding(false);
        box.getStyle()
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)").set("padding", "8px");
        box.setWidthFull();
        return box;
    }

    private H3 seccion(String texto) {
        H3 h = new H3(texto);
        h.getStyle().set("color", "#37474f").set("margin-bottom", "0");
        return h;
    }

    private Span badgeNivel(FilaAlerta fila) {
        NivelAlerta nivel = fila.alerta().getNivel();
        String fondo = (nivel == NivelAlerta.CRITICO) ? "#c62828" : "#ef6c00";
        Span span = new Span(nivel.name());
        span.getStyle()
                .set("padding", "4px 14px").set("border-radius", "12px")
                .set("font-weight", "700").set("font-size", "0.82em")
                .set("color", "#ffffff").set("background-color", fondo);
        return span;
    }

    private Span banner(String texto) {
        Span span = new Span(texto);
        span.getStyle()
                .set("padding", "12px 18px").set("border-radius", "12px")
                .set("font-weight", "600")
                .set("color", "#1b5e20").set("background-color", "#c8e6c9");
        return span;
    }

    /** Texto que se muestra completo en varias lineas dentro de la celda. */
    private Span textoEnvuelto(String texto) {
        Span span = new Span(texto);
        span.getStyle()
                .set("white-space", "normal")
                .set("line-height", "1.35")
                .set("display", "block")
                .set("padding", "6px 0");
        return span;
    }
}