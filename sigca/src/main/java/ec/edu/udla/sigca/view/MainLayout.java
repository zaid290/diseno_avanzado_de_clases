package ec.edu.udla.sigca.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

/**
 * Layout principal compartido por todas las vistas: barra superior con el
 * nombre del sistema y un menu lateral de navegacion.
 */
public class MainLayout extends AppLayout {

    public MainLayout() {
        // ----- Barra superior -----
        Span logo = new Span(VaadinIcon.CLOUD.create());
        logo.getStyle().set("color", "#1565c0").set("margin-right", "8px");

        Span titulo = new Span("SIGCA");
        titulo.getStyle()
                .set("font-size", "1.3em")
                .set("font-weight", "800")
                .set("color", "#0d47a1");

        Span subtitulo = new Span("Calidad del Aire");
        subtitulo.getStyle()
                .set("font-size", "0.9em")
                .set("color", "#607d8b")
                .set("margin-left", "10px");

        VerticalLayout marca = new VerticalLayout(
                new Span(logo, titulo), subtitulo);
        marca.setPadding(false);
        marca.setSpacing(false);
        marca.getStyle().set("margin-left", "8px");

        addToNavbar(new DrawerToggle(), marca);

        // ----- Menu lateral -----
        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Monitoreo", DashboardView.class,
                VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Alertas y recomendaciones", AlertasView.class,
                VaadinIcon.BELL.create()));
        nav.addItem(new SideNavItem("Registrar medicion", RegistrarMedicionView.class,
                VaadinIcon.PLUS_CIRCLE.create()));
        nav.addItem(new SideNavItem("Gestion de zonas", GestionZonasView.class,
                VaadinIcon.MAP_MARKER.create()));
        addToDrawer(nav);

        setPrimarySection(Section.DRAWER);
    }
}
