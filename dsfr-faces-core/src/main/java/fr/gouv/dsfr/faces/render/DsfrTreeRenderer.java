package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrEventSource;
import fr.gouv.dsfr.faces.component.DsfrTree;
import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import fr.gouv.dsfr.faces.event.TreeToggleEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Tree of nested lists (disclosure buttons, as the DSFR side menu):
 * <pre>{@code
 * <div id="form-tree" class="dsfr-faces-tree" data-dsfr-faces-tree="ajax">
 *   <input type="hidden" name="form-tree-expanded" value="0"><input type="hidden" name="form-tree-selection" value="0.1">
 *   <ul class="dsfr-faces-tree__list">
 *     <li id="form-tree-0" class="dsfr-faces-tree__node" data-key="0">
 *       <div class="dsfr-faces-tree__row">
 *         <button type="button" id="form-tree-0-toggle" class="dsfr-faces-tree__toggle" aria-expanded="true"
 *                 aria-controls="form-tree-0-children" aria-labelledby="form-tree-0-toggle-text form-tree-0-label">
 *           <span class="fr-sr-only" id="form-tree-0-toggle-text">Sous-éléments de</span></button>
 *         <a href="#" id="form-tree-0-label" class="dsfr-faces-tree__label" data-dsfr-faces-tree-select="0">France</a>
 *       </div>
 *       <ul id="form-tree-0-children" class="dsfr-faces-tree__list">…</ul>
 *     </li>
 *   </ul>
 * </div>
 * }</pre>
 * Leaves have a spacer instead of the button; the selected node has {@code aria-current="true"}. Without
 * selection ({@code selectionType="none"}) the label is a {@code span}.
 */
@FacesRenderer(componentFamily = UIData.COMPONENT_FAMILY, rendererType = DsfrTree.RENDERER_TYPE)
public class DsfrTreeRenderer extends DsfrRendererBase {

    @Override
    public void decode(FacesContext context, UIComponent component) {
        DsfrTree tree = (DsfrTree) component;
        String id = tree.getClientId(context);
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        String expanded = params.get(id + "-expanded");
        if (expanded != null) {
            Set<String> old = tree.getExpandedKeys();
            Set<String> now = new LinkedHashSet<>(Arrays.stream(expanded.trim().split("\\s+"))
                    .filter(k -> !k.isEmpty()).toList());
            tree.setExpandedKeys(now);
            if (tree.hasToggleListeners()) {
                for (String key : now) {
                    if (!old.contains(key)) {
                        DsfrEventSource.queue(tree, new TreeToggleEvent(tree, key, true));
                    }
                }
                for (String key : old) {
                    if (!now.contains(key)) {
                        DsfrEventSource.queue(tree, new TreeToggleEvent(tree, key, false));
                    }
                }
            }
        }
        String selection = params.get(id + "-selection");
        if (selection != null && !"none".equals(selectionType(tree))
                && !selection.equals(Objects.toString(tree.getSelectionKey(), ""))) {
            Collection<Object> old = tree.getSelection();
            tree.setSelectionKey(selection.isEmpty() ? null : selection);
            tree.queueEvent(new TreeSelectionChangeEvent(tree, old, tree.getSelection()));
        }
        decodeBehaviors(context, component);
    }

    private static String selectionType(UIComponent tree) {
        String type = str(tree, "selectionType");
        return isBlank(type) ? "client" : type;
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        DsfrTree tree = (DsfrTree) component;
        String id = tree.getClientId(context);
        String selectionType = selectionType(tree);
        List<DsfrTree.Row> rows = tree.getTreeRows();
        Set<String> expanded = tree.getExpandedKeys();
        String selected = tree.getSelectionKey();
        if (selected != null) { // the selected node is visible
            for (String key = parent(selected); key != null; key = parent(key)) {
                expanded.add(key);
            }
        }
        tree.setExpandedKeys(expanded); // as rendered: the next decode compares with it (toggle events)

        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", tree);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("dsfr-faces-tree", str(tree, "styleClass")), null);
        w.writeAttribute("data-dsfr-faces-tree", selectionType, null);
        attr(w, "data-onselectionchange", behaviorScript(context, tree, "selectionchange", id));
        attr(w, "data-dsfr-faces-notify", notifyRender(context, tree, "toggleType", tree.hasToggleListeners()));
        hidden(w, id + "-expanded", String.join(" ", expanded));
        hidden(w, id + "-selection", selected == null ? "" : selected);
        try {
            if (rows.isEmpty()) {
                w.startElement("ul", null);
                w.writeAttribute("class", "dsfr-faces-tree__list", null);
                w.endElement("ul");
            } else {
                renderList(context, tree, rows, 0, 0, null, false, expanded, selected, !"none".equals(selectionType));
            }
        } finally {
            tree.setRowIndex(-1);
        }
        w.endElement("div");
    }

    private static void hidden(ResponseWriter w, String name, String value) throws IOException {
        w.startElement("input", null);
        w.writeAttribute("type", "hidden", null);
        w.writeAttribute("name", name, null);
        w.writeAttribute("value", value, null);
        w.endElement("input");
    }

    private static String parent(String key) {
        int dot = key.lastIndexOf('.');
        return dot < 0 ? null : key.substring(0, dot);
    }

    /** Nodes of one level from {@code start}; returns the index of the first row after them. */
    private static int renderList(FacesContext context, DsfrTree tree, List<DsfrTree.Row> rows, int start, int depth,
                                  String listId, boolean hidden, Set<String> expanded, String selected,
                                  boolean selectable) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("ul", null);
        attr(w, "id", listId);
        w.writeAttribute("class", "dsfr-faces-tree__list", null);
        if (hidden) {
            w.writeAttribute("hidden", "hidden", null);
        }
        int i = start;
        while (i < rows.size() && rows.get(i).depth() == depth) {
            DsfrTree.Row row = rows.get(i);
            tree.setRowIndex(i);
            String rowId = tree.getContainerClientId(context);
            boolean open = expanded.contains(row.key());
            w.startElement("li", null);
            w.writeAttribute("id", rowId, null);
            w.writeAttribute("class", classes("dsfr-faces-tree__node", row.leaf() ? "dsfr-faces-tree__node--leaf" : null),
                    null);
            w.writeAttribute("data-key", row.key(), null);
            w.startElement("div", null);
            w.writeAttribute("class", "dsfr-faces-tree__row", null);
            if (row.leaf()) {
                w.startElement("span", null);
                w.writeAttribute("class", "dsfr-faces-tree__spacer", null);
                w.writeAttribute("aria-hidden", "true", null);
                w.endElement("span");
            } else {
                w.startElement("button", null);
                w.writeAttribute("type", "button", null);
                w.writeAttribute("id", rowId + "-toggle", null);
                w.writeAttribute("class", "dsfr-faces-tree__toggle", null);
                w.writeAttribute("aria-expanded", String.valueOf(open), null);
                w.writeAttribute("aria-controls", rowId + "-children", null);
                w.writeAttribute("aria-labelledby", rowId + "-toggle-text " + rowId + "-label", null);
                w.startElement("span", null);
                w.writeAttribute("class", "fr-sr-only", null);
                w.writeAttribute("id", rowId + "-toggle-text", null);
                w.writeText("Sous-éléments de", null);
                w.endElement("span");
                w.endElement("button");
            }
            boolean isSelected = row.key().equals(selected);
            w.startElement(selectable ? "a" : "span", null);
            w.writeAttribute("id", rowId + "-label", null);
            if (selectable) {
                w.writeAttribute("href", "#", null);
                w.writeAttribute("data-dsfr-faces-tree-select", row.key(), null);
            }
            w.writeAttribute("class", classes("dsfr-faces-tree__label",
                    isSelected ? "dsfr-faces-tree__label--selected" : null), null);
            if (isSelected) {
                w.writeAttribute("aria-current", "true", null);
            }
            if (row.node() == null) {
                w.writeText(String.valueOf(tree.getRowData()), null);
            } else {
                for (UIComponent child : contentOf(row.node())) {
                    if (child.isRendered()) {
                        child.encodeAll(context);
                    }
                }
            }
            w.endElement(selectable ? "a" : "span");
            w.endElement("div");
            i++;
            if (!row.leaf()) {
                i = renderList(context, tree, rows, i, depth + 1, rowId + "-children", !open, expanded, selected,
                        selectable);
            }
            w.endElement("li");
        }
        w.endElement("ul");
        return i;
    }

    /** Children of a dsfr:treeNode, or the facet component itself if it is something else. */
    private static List<UIComponent> contentOf(UIComponent node) {
        if (node instanceof fr.gouv.dsfr.faces.component.DsfrTreeNode) {
            return node.getChildren();
        }
        List<UIComponent> single = new ArrayList<>();
        single.add(node);
        return single;
    }
}
