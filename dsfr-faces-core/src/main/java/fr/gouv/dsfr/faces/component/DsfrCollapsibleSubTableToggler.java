package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:collapsibleSubTableToggler for="sub"/>}: in a column of a {@code dsfr:dataTable}, button showing
 * and hiding the rows of the {@code dsfr:collapsibleSubTable} {@code for} of the same row ({@code aria-expanded},
 * {@code aria-controls}). Replaces {@code rich:collapsibleSubTableToggler}. {@code expandedLabel} /
 * {@code collapsedLabel}: text read by screen readers (default "Masquer le détail" / "Afficher le détail");
 * icon attributes are ignored.
 */
@FacesComponent(DsfrCollapsibleSubTableToggler.COMPONENT_TYPE)
public class DsfrCollapsibleSubTableToggler extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.CollapsibleSubTableToggler";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.CollapsibleSubTableTogglerRenderer";

    public DsfrCollapsibleSubTableToggler() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
