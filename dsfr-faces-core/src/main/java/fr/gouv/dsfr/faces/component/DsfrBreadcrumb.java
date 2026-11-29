package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:breadcrumb>}: DSFR breadcrumb ({@code fr-breadcrumb}). Children {@code dsfr:link}; the last one is the current page.<p>Attributes read by the renderer: label, buttonLabel, styleClass.
 */
@FacesComponent(DsfrBreadcrumb.COMPONENT_TYPE)
public class DsfrBreadcrumb extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Breadcrumb";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.BreadcrumbRenderer";

    public DsfrBreadcrumb() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
