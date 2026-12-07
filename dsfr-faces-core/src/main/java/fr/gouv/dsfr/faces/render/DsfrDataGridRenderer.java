package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrDataGrid;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <div id="form-grid" class="dsfr-faces-data-grid">
 *   <div class="dsfr-faces-data-grid__header">header facet</div>
 *   <div class="fr-grid-row fr-grid-row--gutters" style="--dsfr-faces-columns:3">
 *     <div class="fr-col-12 dsfr-faces-data-grid__cell">…</div> …
 *   </div>
 *   <div class="dsfr-faces-data-grid__footer">footer facet (dsfr:dataScroller)</div>
 * </div>
 * }</pre>
 * The cell width ({@code 100% / columns} from the md breakpoint) comes from dsfr-faces.css.
 */
@FacesRenderer(componentFamily = UIData.COMPONENT_FAMILY, rendererType = DsfrDataGrid.RENDERER_TYPE)
public class DsfrDataGridRenderer extends DsfrIterationRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIData grid = (UIData) component;
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", grid);
        w.writeAttribute("id", grid.getClientId(context), null);
        w.writeAttribute("class", classes("dsfr-faces-data-grid", str(grid, "styleClass")), null);

        String caption = str(grid, "caption");
        if (grid.getFacet("header") != null || grid.getFacet("caption") != null || !isBlank(caption)) {
            w.startElement("div", null);
            w.writeAttribute("class", "dsfr-faces-data-grid__header", null);
            if (!encodeFacet(context, grid, "header") && !encodeFacet(context, grid, "caption")) {
                w.writeText(caption, null);
            }
            w.endElement("div");
        }

        w.startElement("div", null);
        w.writeAttribute("class", "fr-grid-row fr-grid-row--gutters", null);
        w.writeAttribute("style", "--dsfr-faces-columns:" + columns(grid), null);
        String cellClass = str(grid, "cellClass");
        int count = forEachRow(context, grid, index -> {
            w.startElement("div", null);
            w.writeAttribute("class", classes("fr-col-12 dsfr-faces-data-grid__cell", cellClass), null);
            encodeRowChildren(context, grid);
            w.endElement("div");
        });
        w.endElement("div");
        if (count == 0) {
            UIComponent noData = grid.getFacet("noData");
            String label = str(grid, "noDataLabel");
            if (noData != null || !isBlank(label)) {
                w.startElement("p", null);
                w.writeAttribute("class", "dsfr-faces-data-grid__no-data", null);
                if (!encodeFacet(context, grid, "noData")) {
                    w.writeText(label, null);
                }
                w.endElement("p");
            }
        }

        if (grid.getFacet("footer") != null) {
            w.startElement("div", null);
            w.writeAttribute("class", "dsfr-faces-data-grid__footer", null);
            encodeFacet(context, grid, "footer");
            w.endElement("div");
        }
        w.endElement("div");
    }

    private static int columns(UIComponent grid) {
        try {
            String columns = str(grid, "columns");
            return columns == null ? 1 : Math.max(1, Integer.parseInt(columns.trim()));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
