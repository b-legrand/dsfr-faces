package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:skiplinks>}: DSFR skip links ({@code fr-skiplinks}), first element of the body (RGAA). Children {@code dsfr:link}; without children: content, menu, search and footer of the page, found in the view.<p>Attributes read by the renderer: label, content.
 */
@FacesComponent(DsfrSkiplinks.COMPONENT_TYPE)
public class DsfrSkiplinks extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Skiplinks";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.SkiplinksRenderer";

    public DsfrSkiplinks() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
