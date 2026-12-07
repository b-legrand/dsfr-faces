package fr.gouv.dsfr.faces.render;

import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.context.FacesContext;

import java.io.IOException;

/**
 * Row iteration of the {@code UIData} components rendered as lists or grids ({@code dsfr:list},
 * {@code dsfr:dataGrid}): current page ({@code first} / {@code rows}), facets rendered outside any row.
 */
public abstract class DsfrIterationRendererBase extends DsfrRendererBase {

    @FunctionalInterface
    protected interface RowWriter {
        /** Called with the row selected; {@code index} is the position on the page (0 = first row shown). */
        void write(int index) throws IOException;
    }

    /** Writes the rows of the current page; returns the number of rows written. */
    protected static int forEachRow(FacesContext context, UIData data, RowWriter writer) throws IOException {
        int first = data.getFirst();
        int rows = data.getRows();
        int written = 0;
        try {
            for (int i = first; rows <= 0 || i < first + rows; i++) {
                data.setRowIndex(i);
                if (!data.isRowAvailable()) {
                    break;
                }
                writer.write(written++);
            }
        } finally {
            data.setRowIndex(-1);
        }
        return written;
    }

    /** The rendered children of the component, for the current row. */
    protected static void encodeRowChildren(FacesContext context, UIComponent component) throws IOException {
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
            }
        }
    }

    /** Renders a facet outside any row; returns false if there is none. */
    protected static boolean encodeFacet(FacesContext context, UIData data, String name) throws IOException {
        UIComponent facet = data.getFacet(name);
        if (facet == null || !facet.isRendered()) {
            return false;
        }
        data.setRowIndex(-1);
        facet.encodeAll(context);
        return true;
    }
}
