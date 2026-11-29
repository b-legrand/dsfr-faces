package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:footer>}: DSFR footer ({@code fr-footer}): Marianne block, operator logo, description, links to the State sites, bottom links (child {@code dsfr:link}), licence (facet {@code copy}).<p>Attributes read by the renderer: logo, homeHref, homeTitle, description, operatorSrc, operatorAlt, operatorStyle, govLinks, license, styleClass.
 */
@FacesComponent(DsfrFooter.COMPONENT_TYPE)
public class DsfrFooter extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Footer";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.FooterRenderer";

    public DsfrFooter() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
