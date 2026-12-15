package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:columnGroup>} in the {@code header} (or {@code footer}) facet of a {@code dsfr:dataTable}: header
 * rows of grouped cells. Its {@code dsfr:column} children are cells ({@code colspan}, {@code rowspan}); a column
 * with {@code breakRowBefore="true"} starts a new row. Replaces {@code rich:columnGroup} (in a table facet; a
 * column group in the body is not supported).
 */
@FacesComponent(DsfrColumnGroup.COMPONENT_TYPE)
public class DsfrColumnGroup extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.ColumnGroup";

    public DsfrColumnGroup() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
