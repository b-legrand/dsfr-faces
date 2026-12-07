package fr.gouv.dsfr.faces.component;

import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:dataGrid value="#{…}" var="item" columns="3" elements="9">}: the rows laid out on the DSFR grid
 * ({@code fr-grid-row}), {@code columns} cells per line from the md breakpoint, one per line on small screens.
 * Replaces {@code rich:dataGrid}. {@code elements} (or {@code rows}) is the page size, for a
 * {@code dsfr:dataScroller} placed in the {@code footer} facet (no {@code for} needed there) or elsewhere.
 * <p>
 * Attributes read by the renderer: columns (default 1), caption, rowKeyVar, cellClass, styleClass; facets
 * header (or caption), footer, noData.
 */
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
@FacesComponent(DsfrDataGrid.COMPONENT_TYPE)
public class DsfrDataGrid extends DsfrRowsData {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DataGrid";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DataGridRenderer";

    public DsfrDataGrid() {
        setRendererType(RENDERER_TYPE);
    }

    /** Page size, RichFaces name of {@code rows} (0: everything). */
    public int getElements() {
        return getRows();
    }

    public void setElements(int elements) {
        setRows(elements);
    }

    @Override
    public int getRows() {
        Object elements = getStateHelper().eval("elements");
        if (elements != null) {
            return elements instanceof Number n ? n.intValue() : Integer.parseInt(elements.toString().trim());
        }
        return super.getRows();
    }
}
