package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:link>}: GET link (like {@code h:link}): {@code href} or {@code outcome} (+ {@code f:param}). Alone: a DSFR link ({@code fr-link}). Inside skiplinks, header, navigation, breadcrumb or footer: an item of that container, styled by it. A link with links inside is a submenu of {@code dsfr:navigation}.<p>Attributes read by the renderers: value, href, outcome, fragment, includeViewParams, icon, iconPosition, title, target, current, styleClass.
 */
@FacesComponent(DsfrLink.COMPONENT_TYPE)
public class DsfrLink extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Link";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.LinkRenderer";

    public DsfrLink() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
