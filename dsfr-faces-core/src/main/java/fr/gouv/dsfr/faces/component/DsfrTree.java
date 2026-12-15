package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import fr.gouv.dsfr.faces.event.TreeToggleEvent;
import fr.gouv.dsfr.faces.event.TreeToggleListener;
import jakarta.el.MethodExpression;
import jakarta.el.ValueExpression;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.behavior.ClientBehaviorHolder;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AbortProcessingException;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * {@code <dsfr:tree value="#{bean.roots}" var="node" nodeType="#{node.type}">}: tree of nested lists, each node
 * with a button showing or hiding its children and, if selectable, a link selecting it. Replaces
 * {@code rich:tree} (the DSFR has no tree: disclosure buttons, as the DSFR side menu).
 * <p>
 * Model: {@code value} is a {@code javax.swing.tree.TreeNode} (its children are the first level), or a
 * collection / array of them; children: {@code TreeNode.children()}. Or {@code dsfr:treeModelAdaptor} /
 * {@code dsfr:treeModelRecursiveAdaptor} children. The tree is iterated as rows ({@code UIData}, every node is a
 * row, in document order): row keys are the positions, e.g. {@code "0.2.1"}; {@link #setRowKey(Object)} and
 * {@link #getRowData()} give the data of a key, as {@code AbstractTree} in RichFaces.
 * <p>
 * Content of a node: the {@code dsfr:treeNode} child whose {@code type} is the {@code nodeType} of the node
 * (without {@code nodeType}: the first one), or that of its adaptor; otherwise, with {@code useDefaultNode} or
 * without {@code nodeType}, the facet {@code defaultNode}, else the text of the data. Nodes without content are
 * not rendered, with their children.
 * <p>
 * Nodes open and close in the browser (expanded nodes are kept across requests); {@code toggleType} is
 * ignored. {@code selectionType}: {@code client} (default: sent with the next request), {@code ajax} (request
 * re-rendering the tree, or the {@code selectionchange} behaviors) or {@code server} (submits the form);
 * {@code none}: no selection. {@code selectionChangeListener}: {@code void m(TreeSelectionChangeEvent)}.
 */
@FacesComponent(DsfrTree.COMPONENT_TYPE)
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
public class DsfrTree extends DsfrRowsData implements ClientBehaviorHolder, DsfrEventSource {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Tree";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.TreeRenderer";

    private static final Collection<String> EVENT_NAMES = List.of("selectionchange");

    /** Content component meaning "not rendered". */
    private static final UIComponent SKIP = new DsfrTreeNode();

    /** A node: key, depth (0 for the first level), content component (null: text of the data), leaf. */
    public record Row(String key, int depth, UIComponent node, boolean leaf) {
    }

    /** A node before its key: data, adaptor producing it (null: value / TreeNode children). */
    private record Item(Object data, DsfrTreeModelAdaptor adaptor) {
    }

    private transient List<Row> rows;
    private transient DataModel<Object> model;

    public DsfrTree() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public Collection<String> getEventNames() {
        return EVENT_NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return "selectionchange";
    }

    // ------------------------------------------------------------------ state

    public String getSelectionKey() {
        return (String) getStateHelper().get("selectionKey");
    }

    public void setSelectionKey(String key) {
        getStateHelper().put("selectionKey", key);
    }

    /** Selected row keys (at most one). */
    public Collection<Object> getSelection() {
        String key = getSelectionKey();
        return key == null ? List.of() : List.of(key);
    }

    /** Keys of the expanded nodes. */
    public Set<String> getExpandedKeys() {
        String keys = (String) getStateHelper().get("expandedKeys");
        Set<String> result = new LinkedHashSet<>();
        if (keys != null && !keys.isBlank()) {
            Collections.addAll(result, keys.trim().split("\\s+"));
        }
        return result;
    }

    public void setExpandedKeys(Collection<String> keys) {
        getStateHelper().put("expandedKeys", String.join(" ", keys));
    }

    public MethodExpression getSelectionChangeListener() {
        return (MethodExpression) getStateHelper().get("selectionChangeListener");
    }

    public void setSelectionChangeListener(MethodExpression listener) {
        getStateHelper().put("selectionChangeListener", listener);
    }

    // ------------------------------------------------------------------ row keys (RichFaces AbstractTree API)

    /** Key of the current row, or null outside a row. */
    public Object getRowKey() {
        int index = getRowIndex();
        List<Row> all = getTreeRows();
        return index < 0 || index >= all.size() ? null : all.get(index).key();
    }

    /** Makes the row of this key current ({@code null}: no row). */
    public void setRowKey(Object key) {
        if (key == null) {
            setRowIndex(-1);
            return;
        }
        List<Row> all = getTreeRows();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).key().equals(key.toString())) {
                setRowIndex(i);
                return;
            }
        }
        setRowIndex(-1);
    }

    /** True if the content of the current row is {@code node}. */
    boolean isCurrentNode(UIComponent node) {
        int index = getRowIndex();
        return rows != null && index >= 0 && index < rows.size() && rows.get(index).node() == node;
    }

    /** True if the tree or one of its tree nodes has toggle listeners. */
    public boolean hasToggleListeners() {
        if (getListeners(TreeToggleListener.class).length > 0) {
            return true;
        }
        Deque<UIComponent> pending = new ArrayDeque<>(getChildren());
        while (!pending.isEmpty()) {
            UIComponent c = pending.pop();
            if (c instanceof DsfrTreeNode node && node.getListeners(TreeToggleListener.class).length > 0) {
                return true;
            }
            pending.addAll(c.getChildren());
        }
        return false;
    }

    @Override
    public void broadcast(FacesEvent event) throws AbortProcessingException {
        if (event instanceof TreeToggleEvent toggle) {
            // listeners of the tree, then of the tree node of the toggled node, in the row of the node
            int previous = getRowIndex();
            setRowKey(toggle.getRowKey());
            try {
                super.broadcast(event);
                int index = getRowIndex();
                if (index >= 0 && rows.get(index).node() instanceof DsfrTreeNode node) {
                    for (FacesListener listener : node.getListeners(TreeToggleListener.class)) {
                        event.processListener(listener);
                    }
                }
            } finally {
                setRowIndex(previous);
            }
            return;
        }
        super.broadcast(event);
        MethodExpression listener = getSelectionChangeListener();
        if (event instanceof TreeSelectionChangeEvent && listener != null) {
            listener.invoke(getFacesContext().getELContext(), new Object[] {event});
        }
    }

    // ------------------------------------------------------------------ model

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        rows = null; // the data may have changed during invoke application
        model = null;
        super.encodeBegin(context);
    }

    /** The nodes, in document order. */
    public List<Row> getTreeRows() {
        getDataModel();
        return rows;
    }

    @Override
    protected DataModel getDataModel() {
        if (model == null) {
            build();
        }
        return model;
    }

    private void build() {
        FacesContext context = getFacesContext();
        String var = getVar();
        Map<String, Object> requestMap = context.getExternalContext().getRequestMap();
        Object previous = var == null ? null : requestMap.get(var);
        List<Row> builtRows = new ArrayList<>();
        List<Object> data = new ArrayList<>();
        try {
            List<Item> top = new ArrayList<>();
            Object value = getValue();
            if (isTreeNode(value)) {
                for (Object child : treeChildren(value)) {
                    top.add(new Item(child, null));
                }
            } else {
                for (Object element : elements(value)) {
                    top.add(new Item(element, null));
                }
            }
            if (var != null) {
                requestMap.remove(var);
            }
            for (UIComponent child : getChildren()) {
                if (child instanceof DsfrTreeModelAdaptor adaptor && adaptor.isRendered()) {
                    top.addAll(adaptorItems(adaptor, true));
                }
            }
            emit(top, null, 0, builtRows, data, var, requestMap);
        } finally {
            if (var != null) {
                if (previous == null) {
                    requestMap.remove(var);
                } else {
                    requestMap.put(var, previous);
                }
            }
        }
        rows = builtRows;
        model = new ListDataModel<>(data);
    }

    private void emit(List<Item> items, String parentKey, int depth, List<Row> out, List<Object> data, String var,
                      Map<String, Object> requestMap) {
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            String key = parentKey == null ? String.valueOf(i) : parentKey + "." + i;
            if (var != null) {
                requestMap.put(var, item.data());
            }
            UIComponent node = content(item);
            if (node == SKIP) {
                continue;
            }
            int index = out.size();
            out.add(null);
            data.add(item.data());
            List<Item> children = children(item);
            emit(children, key, depth + 1, out, data, var, requestMap);
            out.set(index, new Row(key, depth, node, out.size() == index + 1));
        }
    }

    /** Children of a node (the variable of the tree is set to its data). */
    private List<Item> children(Item item) {
        List<Item> children = new ArrayList<>();
        if (item.adaptor() == null) {
            for (Object child : treeChildren(item.data())) {
                children.add(new Item(child, null));
            }
            return children;
        }
        DsfrTreeModelAdaptor adaptor = item.adaptor();
        if (Boolean.TRUE.equals(asBoolean(adaptor.getAttributes().get("leaf")))) {
            return children;
        }
        if (adaptor instanceof DsfrTreeModelRecursiveAdaptor) {
            children.addAll(adaptorItems(adaptor, false));
        }
        for (UIComponent child : adaptor.getChildren()) {
            if (child instanceof DsfrTreeModelAdaptor nested && nested.isRendered()) {
                children.addAll(adaptorItems(nested, true));
            }
        }
        return children;
    }

    /** Items of an adaptor: {@code roots} (first level of a recursive adaptor, if set) or {@code nodes}. */
    private List<Item> adaptorItems(DsfrTreeModelAdaptor adaptor, boolean firstLevel) {
        ValueExpression expression = null;
        if (firstLevel && adaptor instanceof DsfrTreeModelRecursiveAdaptor) {
            expression = adaptor.getValueExpression("roots");
        }
        if (expression == null) {
            expression = adaptor.getValueExpression("nodes");
        }
        Object value = expression == null ? adaptor.getAttributes().get("nodes")
                : expression.getValue(getFacesContext().getELContext());
        List<Item> items = new ArrayList<>();
        for (Object element : elements(value)) {
            items.add(new Item(element, adaptor));
        }
        return items;
    }

    /** Content component of a node (variable set), null for the text of the data, or SKIP. */
    private UIComponent content(Item item) {
        if (item.adaptor() != null) {
            for (UIComponent child : item.adaptor().getChildren()) {
                if (child instanceof DsfrTreeNode node && node.isRenderedAttribute()) {
                    return node;
                }
            }
            return defaultNode();
        }
        ValueExpression nodeType = getValueExpression("nodeType");
        Object typeValue = nodeType == null ? getAttributes().get("nodeType")
                : nodeType.getValue(getFacesContext().getELContext());
        String type = typeValue == null ? null : typeValue.toString();
        List<DsfrTreeNode> nodes = new ArrayList<>();
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrTreeNode node && node.isRenderedAttribute()) {
                nodes.add(node);
            }
        }
        if (type == null) {
            return nodes.isEmpty() ? defaultNode() : nodes.get(0);
        }
        for (DsfrTreeNode node : nodes) {
            if (type.equals(Objects.toString(node.getAttributes().get("type"), null))) {
                return node;
            }
        }
        return Boolean.TRUE.equals(asBoolean(getAttributes().get("useDefaultNode"))) ? defaultNode() : SKIP;
    }

    private UIComponent defaultNode() {
        UIComponent facet = getFacet("defaultNode");
        return facet != null ? facet : null;
    }

    private static Boolean asBoolean(Object value) {
        return value == null ? null : value instanceof Boolean b ? b : Boolean.valueOf(value.toString());
    }

    static List<Object> elements(Object value) {
        List<Object> result = new ArrayList<>();
        if (value == null) {
            return result;
        }
        if (value instanceof Map<?, ?> map) {
            result.addAll(map.values());
        } else if (value instanceof Iterable<?> iterable) {
            iterable.forEach(result::add);
        } else if (value.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(value); i++) {
                result.add(Array.get(value, i));
            }
        } else {
            result.add(value);
        }
        return result;
    }

    // javax.swing.tree.TreeNode (java.desktop), referenced only here
    private static boolean isTreeNode(Object value) {
        try {
            return value instanceof javax.swing.tree.TreeNode;
        } catch (NoClassDefFoundError e) {
            return false;
        }
    }

    private static List<Object> treeChildren(Object value) {
        List<Object> children = new ArrayList<>();
        if (isTreeNode(value)) {
            javax.swing.tree.TreeNode node = (javax.swing.tree.TreeNode) value;
            Enumeration<? extends javax.swing.tree.TreeNode> e = node.children();
            while (e != null && e.hasMoreElements()) {
                children.add(e.nextElement());
            }
        }
        return children;
    }

    // ------------------------------------------------------------------ listeners (DsfrEventSource)

    @Override
    public void addListener(FacesListener listener) {
        addFacesListener(listener);
    }

    @Override
    public void removeListener(FacesListener listener) {
        removeFacesListener(listener);
    }

    @Override
    public FacesListener[] getListeners(Class<? extends FacesListener> type) {
        return getFacesListeners(type);
    }
}
