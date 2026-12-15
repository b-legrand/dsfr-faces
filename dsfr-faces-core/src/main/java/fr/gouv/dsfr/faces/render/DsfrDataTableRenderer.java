package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrCollapsibleSubTable;
import fr.gouv.dsfr.faces.component.DsfrColumn;
import fr.gouv.dsfr.faces.component.DsfrColumnGroup;
import fr.gouv.dsfr.faces.component.DsfrDataScroller;
import fr.gouv.dsfr.faces.component.DsfrDataTable;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIColumn;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * DSFR table:
 * <pre>{@code
 * <div id="form-table" class="fr-table fr-table--sm"><div class="fr-table__wrapper"><div class="fr-table__container">
 *   <div class="fr-table__content"><table id="form-table-table">
 *     <caption>Titre</caption>
 *     <thead><tr><th scope="col" aria-sort="ascending"><div class="fr-cell--sort"><span class="fr-cell__title">Nom</span>
 *       <button type="submit" id="form-table-sort-0" name="form-table-sort-0" class="fr-btn--sort-asc fr-btn fr-btn--sm">Trier</button></div></th></tr></thead>
 *     <tbody><tr class="…"><td>…</td></tr></tbody>
 *     <tfoot>…</tfoot>
 *   </table></div>
 * </div></div></div>
 * }</pre>
 * Also used for {@code h:dataTable} by the dsfr-faces-html module (any {@link UIData}; sorting only with
 * {@link DsfrDataTable}). A sort click re-renders the table and its scrollers with ajax.
 */
@FacesRenderer(componentFamily = UIData.COMPONENT_FAMILY, rendererType = DsfrDataTable.RENDERER_TYPE)
public class DsfrDataTableRenderer extends DsfrRendererBase {

    static String sortButtonId(String tableId, int column) {
        return tableId + "-sort-" + column;
    }

    @Override
    public void decode(FacesContext context, UIComponent component) {
        if (!(component instanceof DsfrDataTable table)) {
            return;
        }
        String id = table.getClientId(context);
        List<UIColumn> columns = columns(table);
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i) instanceof DsfrColumn column && column.isSortable()
                    && isSubmitted(context, sortButtonId(id, i))) {
                table.toggleSort(column);
                return;
            }
        }
    }

    @Override
    public void encodeChildren(FacesContext context, UIComponent component) throws IOException {
        UIData table = (UIData) component;
        String id = table.getClientId(context);
        List<UIColumn> columns = columns(table);
        ResponseWriter w = context.getResponseWriter();

        String size = str(table, "size");
        w.startElement("div", null);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-table",
                "sm".equals(size) || "lg".equals(size) ? "fr-table--" + size : null,
                bool(table, "bordered") ? "fr-table--bordered" : null,
                bool(table, "noScroll") ? "fr-table--no-scroll" : null,
                str(table, "styleClass")), null);
        for (String cssClass : List.of("fr-table__wrapper", "fr-table__container", "fr-table__content")) {
            w.startElement("div", null);
            w.writeAttribute("class", cssClass, null);
        }
        w.startElement("table", table);
        w.writeAttribute("id", id + "-table", null);

        UIComponent headerFacet = table.getFacet("header");
        DsfrColumnGroup headerGroup = headerFacet instanceof DsfrColumnGroup group && group.isRendered() ? group : null;
        UIComponent footerFacet = table.getFacet("footer");
        DsfrColumnGroup footerGroup = footerFacet instanceof DsfrColumnGroup group && group.isRendered() ? group : null;
        UIComponent captionFacet = table.getFacet("caption") != null || headerGroup != null
                ? table.getFacet("caption") : headerFacet;
        String caption = str(table, "caption");
        if ((captionFacet != null && captionFacet.isRendered()) || !isBlank(caption)) {
            w.startElement("caption", null);
            if (captionFacet != null && captionFacet.isRendered()) {
                captionFacet.encodeAll(context);
            } else {
                w.writeText(caption, null);
            }
            w.endElement("caption");
        }

        writeHeader(context, table, id, columns, headerGroup);
        writeBody(context, table, columns);
        writeFooter(context, columns, footerGroup);

        w.endElement("table");
        for (int i = 0; i < 4; i++) {
            w.endElement("div");
        }
    }

    private static List<UIColumn> columns(UIData table) {
        List<UIColumn> columns = new ArrayList<>();
        for (UIComponent child : table.getChildren()) {
            if (child instanceof UIColumn column && column.isRendered()) {
                columns.add(column);
            }
        }
        return columns;
    }

    private static void writeHeader(FacesContext context, UIData table, String id, List<UIColumn> columns,
                                    DsfrColumnGroup group) throws IOException {
        boolean columnHeaders = columns.stream().anyMatch(c -> c.getHeader() != null || isSortable(c));
        if (!columnHeaders && group == null) {
            return;
        }
        ResponseWriter w = context.getResponseWriter();
        String render = null;
        w.startElement("thead", null);
        if (group != null) {
            writeGroupRows(context, group, "th");
        }
        if (!columnHeaders) {
            w.endElement("thead");
            return;
        }
        w.startElement("tr", null);
        for (int i = 0; i < columns.size(); i++) {
            UIColumn column = columns.get(i);
            w.startElement("th", null);
            w.writeAttribute("scope", "col", null);
            attr(w, "class", str(column, "headerClass"));
            if (!isSortable(column)) {
                encodeFacet(context, column.getHeader());
                w.endElement("th");
                continue;
            }
            String order = ((DsfrColumn) column).getSortOrder();
            if (!DsfrColumn.UNSORTED.equals(order)) {
                w.writeAttribute("aria-sort", order, null);
            }
            w.startElement("div", null);
            w.writeAttribute("class", "fr-cell--sort", null);
            w.startElement("span", null);
            w.writeAttribute("class", "fr-cell__title", null);
            encodeFacet(context, column.getHeader());
            w.endElement("span");
            String buttonId = sortButtonId(id, i);
            w.startElement("button", null);
            w.writeAttribute("type", "submit", null);
            w.writeAttribute("id", buttonId, null);
            w.writeAttribute("name", buttonId, null);
            w.writeAttribute("class", switch (order) {
                case DsfrColumn.ASCENDING -> "fr-btn--sort-asc fr-btn fr-btn--sm";
                case DsfrColumn.DESCENDING -> "fr-btn--sort-desc fr-btn fr-btn--sm";
                default -> "fr-btn--sort fr-btn fr-btn--sm";
            }, null);
            if (render == null) {
                render = String.join(" ", renderTargets(context, table));
            }
            w.writeAttribute("onclick", ajaxRequest(id, render), null);
            w.writeText("Trier", null);
            w.endElement("button");
            w.endElement("div");
            w.endElement("th");
        }
        w.endElement("tr");
        w.endElement("thead");
    }

    private static boolean isSortable(UIColumn column) {
        return column instanceof DsfrColumn c && c.isSortable();
    }

    /** The table and the scrollers bound to it, re-rendered after a sort (the first page is shown again). */
    private static List<String> renderTargets(FacesContext context, UIData table) {
        List<String> ids = new ArrayList<>();
        ids.add(table.getClientId(context));
        VisitContext visit = VisitContext.createVisitContext(context, null,
                EnumSet.of(VisitHint.SKIP_UNRENDERED, VisitHint.SKIP_ITERATION));
        context.getViewRoot().visitTree(visit, (ctx, c) -> {
            if (c instanceof DsfrDataScroller scroller
                    && Components.find(context, scroller, str(scroller, "for")) == table) {
                ids.add(scroller.getClientId(context));
            }
            return VisitResult.ACCEPT;
        });
        return ids;
    }

    private static void writeBody(FacesContext context, UIData table, List<UIColumn> columns) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String[] rowClasses = split(str(table, "rowClasses"));
        String[] columnClasses = split(str(table, "columnClasses"));
        List<DsfrCollapsibleSubTable> subTables = subTables(table);
        w.startElement("tbody", null);
        int first = table.getFirst();
        int rows = table.getRows();
        int rendered = 0;
        for (int index = first; rows <= 0 || index < first + rows; index++) {
            table.setRowIndex(index);
            if (!table.isRowAvailable()) {
                break;
            }
            w.startElement("tr", null);
            if (rowClasses.length > 0) {
                w.writeAttribute("class", rowClasses[rendered % rowClasses.length], null);
            }
            for (int i = 0; i < columns.size(); i++) {
                UIColumn column = columns.get(i);
                w.startElement("td", null);
                attr(w, "colspan", str(column, "colspan"));
                attr(w, "class", classes(columnClasses.length > 0 ? columnClasses[i % columnClasses.length] : null,
                        str(column, "styleClass")));
                for (UIComponent child : column.getChildren()) {
                    if (child.isRendered()) {
                        child.encodeAll(context);
                    }
                }
                w.endElement("td");
            }
            w.endElement("tr");
            for (DsfrCollapsibleSubTable sub : subTables) {
                writeSubTable(context, sub, columns.size());
            }
            rendered++;
        }
        table.setRowIndex(-1);
        if (rendered == 0) {
            w.startElement("tr", null);
            w.startElement("td", null);
            w.writeAttribute("colspan", String.valueOf(Math.max(1, columns.size())), null);
            facetOrText(context, table, "noData", str(table, "noDataLabel"));
            w.endElement("td");
            w.endElement("tr");
        }
        w.endElement("tbody");
    }

    private static void writeFooter(FacesContext context, List<UIColumn> columns, DsfrColumnGroup group)
            throws IOException {
        boolean columnFooters = columns.stream().anyMatch(c -> c.getFooter() != null && c.getFooter().isRendered());
        if (!columnFooters && group == null) {
            return;
        }
        ResponseWriter w = context.getResponseWriter();
        w.startElement("tfoot", null);
        if (columnFooters) {
            w.startElement("tr", null);
            for (UIColumn column : columns) {
                w.startElement("td", null);
                encodeFacet(context, column.getFooter());
                w.endElement("td");
            }
            w.endElement("tr");
        }
        if (group != null) {
            writeGroupRows(context, group, "td");
        }
        w.endElement("tfoot");
    }

    /**
     * Rows of a dsfr:columnGroup: one cell per column ({@code colspan}, {@code rowspan}), a new row at each
     * {@code breakRowBefore}. Header cells: {@code scope="colgroup"} when they span columns.
     */
    private static void writeGroupRows(FacesContext context, DsfrColumnGroup group, String cell) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        boolean open = false;
        for (UIComponent child : group.getChildren()) {
            if (!(child instanceof UIColumn column) || !column.isRendered()) {
                continue;
            }
            if (open && bool(column, "breakRowBefore")) {
                w.endElement("tr");
                open = false;
            }
            if (!open) {
                w.startElement("tr", null);
                open = true;
            }
            w.startElement(cell, null);
            String colspan = str(column, "colspan");
            if ("th".equals(cell)) {
                w.writeAttribute("scope", isBlank(colspan) || "1".equals(colspan) ? "col" : "colgroup", null);
            }
            attr(w, "colspan", colspan);
            attr(w, "rowspan", str(column, "rowspan"));
            attr(w, "class", str(column, "styleClass"));
            for (UIComponent content : column.getChildren()) {
                if (content.isRendered()) {
                    content.encodeAll(context);
                }
            }
            encodeFacet(context, column.getHeader());
            w.endElement(cell);
        }
        if (open) {
            w.endElement("tr");
        }
    }

    /** Sub-tables of the table (rendered after each row). */
    private static List<DsfrCollapsibleSubTable> subTables(UIData table) {
        List<DsfrCollapsibleSubTable> result = new ArrayList<>();
        for (UIComponent child : table.getChildren()) {
            if (child instanceof DsfrCollapsibleSubTable sub && sub.isRendered()) {
                result.add(sub);
            }
        }
        return result;
    }

    /** Ids of the rows of a sub-table for the current row of its table: rows, then footer rows. */
    public static List<String> subTableRowIds(FacesContext context, DsfrCollapsibleSubTable sub) {
        String base = sub.getClientId(context);
        List<String> ids = new ArrayList<>();
        int count = subTableRowCount(sub);
        for (int i = 0; i < count; i++) {
            ids.add(base + "-row-" + i);
        }
        if (columns(sub).stream().anyMatch(c -> c.getFooter() != null && c.getFooter().isRendered())) {
            ids.add(base + "-footer");
        }
        UIComponent footer = sub.getFacet("footer");
        if (footer != null && footer.isRendered()) {
            ids.add(base + "-summary");
        }
        return ids;
    }

    private static int subTableRowCount(DsfrCollapsibleSubTable sub) {
        int count = sub.getRowCount();
        int rows = sub.getRows();
        return rows > 0 && count > rows ? rows : Math.max(count, 0);
    }

    /** Rows of a sub-table after the current row of its table. */
    private static void writeSubTable(FacesContext context, DsfrCollapsibleSubTable sub, int tableColumns)
            throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String base = sub.getClientId(context);
        boolean hidden = !sub.initiallyExpanded();
        List<UIColumn> columns = columns(sub);
        int count = subTableRowCount(sub);
        try {
            for (int i = 0; i < count; i++) {
                sub.setRowIndex(i);
                if (!sub.isRowAvailable()) {
                    break;
                }
                startSubRow(w, base + "-row-" + i, "dsfr-faces-subtable__row", base, hidden);
                for (UIColumn column : columns) {
                    w.startElement("td", null);
                    attr(w, "colspan", str(column, "colspan"));
                    attr(w, "class", str(column, "styleClass"));
                    for (UIComponent child : column.getChildren()) {
                        if (child.isRendered()) {
                            child.encodeAll(context);
                        }
                    }
                    w.endElement("td");
                }
                w.endElement("tr");
            }
        } finally {
            sub.setRowIndex(-1);
        }
        if (columns.stream().anyMatch(c -> c.getFooter() != null && c.getFooter().isRendered())) {
            startSubRow(w, base + "-footer", "dsfr-faces-subtable__footer", base, hidden);
            for (UIColumn column : columns) {
                w.startElement("td", null);
                encodeFacet(context, column.getFooter());
                w.endElement("td");
            }
            w.endElement("tr");
        }
        UIComponent footer = sub.getFacet("footer");
        if (footer != null && footer.isRendered()) {
            startSubRow(w, base + "-summary", "dsfr-faces-subtable__footer", base, hidden);
            w.startElement("td", null);
            w.writeAttribute("colspan", String.valueOf(Math.max(tableColumns, columns.size())), null);
            footer.encodeAll(context);
            w.endElement("td");
            w.endElement("tr");
        }
    }

    private static void startSubRow(ResponseWriter w, String id, String cssClass, String subTable, boolean hidden)
            throws IOException {
        w.startElement("tr", null);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", cssClass, null);
        w.writeAttribute("data-dsfr-faces-subtable", subTable, null);
        if (hidden) {
            w.writeAttribute("hidden", "hidden", null);
        }
    }

    private static void encodeFacet(FacesContext context, UIComponent facet) throws IOException {
        if (facet != null && facet.isRendered()) {
            facet.encodeAll(context);
        }
    }

    private static String[] split(String classes) {
        return isBlank(classes) ? new String[0] : classes.trim().split("\\s*,\\s*");
    }
}
