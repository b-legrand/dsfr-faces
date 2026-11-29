package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:navigation>}: DSFR main navigation ({@code fr-nav}). Children {@code dsfr:link}; a link with links inside is a submenu.<p>Attributes read by the renderer: label, styleClass.
 */
@FacesComponent(DsfrNavigation.COMPONENT_TYPE)
public class DsfrNavigation extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Navigation";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.NavigationRenderer";

    public DsfrNavigation() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
