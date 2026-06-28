package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import ec.edu.udla.sigca.model.Zona;
import ec.edu.udla.sigca.repository.ZonaRepository;

/**
 * REQUERIMIENTO 7 (apoyo) - Gestion de zonas (CRUD).
 * Lista las zonas y permite crear, editar y eliminar.
 */
@Route(value = "zonas", layout = MainLayout.class)
@PageTitle("SIGCA - Gestion de zonas")
public class GestionZonasView extends VerticalLayout {

    private final ZonaRepository zonaRepository;

    private final Grid<Zona> grid = new Grid<>(Zona.class, false);
    private final TextField nombre = new TextField("Nombre");
    private final NumberField latitud = new NumberField("Latitud");
    private final NumberField longitud = new NumberField("Longitud");
    private final NumberField poblacion = new NumberField("Poblacion");

    private Zona enEdicion; // null = creando una nueva

    public GestionZonasView(ZonaRepository zonaRepository) {
        this.zonaRepository = zonaRepository;

        latitud.setMin(-90);   latitud.setMax(90);
        longitud.setMin(-180); longitud.setMax(180);
        poblacion.setMin(0);   poblacion.setMax(50_000_000);

        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");

        H2 titulo = new H2("Gestion de zonas");
        titulo.getStyle().set("margin", "0").set("color", "#0d47a1");
        Paragraph sub = new Paragraph("Crea, edita o elimina las zonas monitoreadas.");
        sub.getStyle().set("margin-top", "4px").set("color", "#546e7a");
        add(titulo, sub);

        add(crearFormulario());
        add(crearGrid());

        refrescar();
    }

    private VerticalLayout crearFormulario() {
        FormLayout form = new FormLayout(nombre, latitud, longitud, poblacion);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2),
                new FormLayout.ResponsiveStep("900px", 4));

        Button guardar = new Button("Guardar", e -> guardar());
        guardar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button nueva = new Button("Nueva", e -> limpiar());

        HorizontalLayout botones = new HorizontalLayout(guardar, nueva);

        VerticalLayout tarjeta = new VerticalLayout(form, botones);
        tarjeta.setPadding(true);
        tarjeta.getStyle()
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)");
        return tarjeta;
    }

    private VerticalLayout crearGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.addColumn(Zona::getNombre).setHeader("Zona").setAutoWidth(true).setSortable(true);
        grid.addColumn(Zona::getLatitud).setHeader("Latitud").setAutoWidth(true).setSortable(true);
        grid.addColumn(Zona::getLongitud).setHeader("Longitud").setAutoWidth(true).setSortable(true);
        grid.addColumn(Zona::getPoblacionEstimada).setHeader("Poblacion").setAutoWidth(true).setSortable(true);
        grid.addColumn(new ComponentRenderer<>(this::acciones))
                .setHeader("Acciones").setAutoWidth(true);
        grid.setAllRowsVisible(true);

        VerticalLayout tarjeta = new VerticalLayout(grid);
        tarjeta.setPadding(false);
        tarjeta.getStyle()
                .set("background", "#ffffff").set("border-radius", "14px")
                .set("box-shadow", "0 1px 4px rgba(0,0,0,0.08)").set("padding", "8px");
        return tarjeta;
    }

    private HorizontalLayout acciones(Zona zona) {
        Button editar = new Button(VaadinIcon.EDIT.create(), e -> editar(zona));
        editar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        Button eliminar = new Button(VaadinIcon.TRASH.create(), e -> eliminar(zona));
        eliminar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL,
                ButtonVariant.LUMO_ERROR);

        return new HorizontalLayout(editar, eliminar);
    }

    private void editar(Zona zona) {
        enEdicion = zona;
        nombre.setValue(zona.getNombre() != null ? zona.getNombre() : "");
        latitud.setValue(zona.getLatitud());
        longitud.setValue(zona.getLongitud());
        poblacion.setValue(zona.getPoblacionEstimada());
    }

    private void eliminar(Zona zona) {
        zonaRepository.deleteById(zona.getId());
        aviso("Zona eliminada: " + zona.getNombre(), false);
        if (enEdicion != null && zona.getId().equals(enEdicion.getId())) {
            limpiar();
        }
        refrescar();
    }

    private void guardar() {
        if (nombre.isEmpty()) {
            aviso("El nombre es obligatorio.", true);
            return;
        }
        if (v(latitud) < -90 || v(latitud) > 90) {
            aviso("La latitud debe estar entre -90 y 90.", true);
            return;
        }
        if (v(longitud) < -180 || v(longitud) > 180) {
            aviso("La longitud debe estar entre -180 y 180.", true);
            return;
        }
        if (v(poblacion) < 0) {
            aviso("La poblacion no puede ser negativa.", true);
            return;
        }
        Zona zona = (enEdicion != null) ? enEdicion : new Zona();
        zona.setNombre(nombre.getValue());
        zona.setLatitud(v(latitud));
        zona.setLongitud(v(longitud));
        zona.setPoblacionEstimada(v(poblacion));

        zonaRepository.save(zona);
        aviso("Zona guardada: " + zona.getNombre(), false);
        limpiar();
        refrescar();
    }

    private double v(NumberField campo) {
        Double valor = campo.getValue();
        return valor != null ? valor : 0.0;
    }

    private void limpiar() {
        enEdicion = null;
        nombre.clear();
        latitud.clear();
        longitud.clear();
        poblacion.clear();
    }

    private void refrescar() {
        grid.setItems(zonaRepository.findAll());
    }

    private void aviso(String texto, boolean error) {
        Notification n = Notification.show(texto, 3000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }
}
