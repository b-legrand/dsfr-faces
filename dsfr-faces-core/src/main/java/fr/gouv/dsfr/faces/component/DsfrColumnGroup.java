package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:columnGroup>}: replaces {@code rich:columnGroup}. Its {@code dsfr:column} children are cells
 * ({@code colspan}, {@code rowspan}); a column with {@code breakRowBefore="true"} starts a new row.
 * <ul>
 *     <li>In the {@code header} (or {@code footer}) facet of a {@code dsfr:dataTable}: header (footer) rows of
 *     grouped cells.</li>
 *     <li>As a child of the table: a row of its own in each record (the record is rendered as several
 *     {@code tr}); its columns work as the other columns (one client id per row, processed, sortable).
 *     {@code styleClass} and {@code rowClass}: classes of its rows; {@code columnClasses}: of its cells.</li>
 * </ul>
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
