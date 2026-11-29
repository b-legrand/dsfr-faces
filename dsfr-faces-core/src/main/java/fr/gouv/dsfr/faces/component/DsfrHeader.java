package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:header>}: DSFR header ({@code fr-header}): Marianne block, operator logo, service name, tool links (child {@code dsfr:link}), main navigation (child {@code dsfr:navigation}), search (facet {@code search}), mobile menu.<p>Attributes read by the renderer: logo, serviceTitle, serviceTagline, homeHref, homeTitle, operatorSrc, operatorAlt, operatorStyle, styleClass.
 */
@FacesComponent(DsfrHeader.COMPONENT_TYPE)
public class DsfrHeader extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Header";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.HeaderRenderer";

    public DsfrHeader() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
