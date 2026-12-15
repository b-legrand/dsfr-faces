package fr.gouv.dsfr.faces.component;

import jakarta.el.ValueExpression;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.EditableValueHolder;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIColumn;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.component.visit.VisitCallback;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseId;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;

import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * {@code <dsfr:dataTable>}: DSFR table ({@code fr-table}) of {@code dsfr:column} (or {@code h:column})
 * children. Replaces {@code rich:dataTable} and {@code h:dataTable}. Paginated with {@code rows} and a
 * {@code dsfr:dataScroller}; sortable columns (see {@link DsfrColumn}) are sorted here, on a copy of the
 * rows, the sorted order being stable across requests.
 * <p>
 * Attributes read by the renderer: caption (or facets caption / header), size (sm, md, lg), bordered,
 * noScroll, rowClasses, columnClasses, noDataLabel (or facet noData), styleClass.
 */
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
@FacesComponent(DsfrDataTable.COMPONENT_TYPE)
public class DsfrDataTable extends UIData {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DataTable";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DataTableRenderer";

    private transient DataModel<?> sortedSource;
    private transient String sortedKey;
    private transient DataModel<?> sortedModel;

    public DsfrDataTable() {
        setRendererType(RENDERER_TYPE);
    }

    /** The column sorted on (single sort mode), or null. */
    public DsfrColumn getSortedColumn() {
        for (UIComponent child : bodyColumns()) {
            if (child instanceof DsfrColumn column && column.isRendered() && column.isSortable()
                    && !DsfrColumn.UNSORTED.equals(column.getSortOrder())) {
                return column;
            }
        }
        return null;
    }

    /** Next sort order of a column (ascending, then descending, then ascending...); other columns unsorted. */
    public void toggleSort(DsfrColumn sorted) {
        String next = DsfrColumn.ASCENDING.equals(sorted.getSortOrder()) ? DsfrColumn.DESCENDING : DsfrColumn.ASCENDING;
        for (UIComponent child : bodyColumns()) {
            if (child instanceof DsfrColumn column && column != sorted && column.isSortable()
                    && !DsfrColumn.UNSORTED.equals(column.getSortOrder())) {
                column.setSortOrder(DsfrColumn.UNSORTED);
            }
        }
        sorted.setSortOrder(next);
        setFirst(0);
        sortedModel = null;
    }

    /** Columns of the body: column children, and columns of the {@code dsfr:columnGroup} children. */
    private List<UIColumn> bodyColumns() {
        List<UIColumn> columns = new ArrayList<>();
        for (UIComponent child : getChildren()) {
            if (child instanceof UIColumn column) {
                columns.add(column);
            } else if (child instanceof DsfrColumnGroup group) {
                for (UIComponent groupChild : group.getChildren()) {
                    if (groupChild instanceof UIColumn column) {
                        columns.add(column);
                    }
                }
            }
        }
        return columns;
    }

    /**
     * UIData resets the client ids of its columns only: those of the sub-tables and of the column groups of
     * the body (which contain the row index) are reset here.
     */
    @Override
    public void setRowIndex(int rowIndex) {
        if (getChildCount() == 0) {
            super.setRowIndex(rowIndex);
            return;
        }
        FacesContext context = getFacesContext();
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrColumnGroup) {
                saveGroupState(context, child);
            }
        }
        super.setRowIndex(rowIndex);
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrCollapsibleSubTable) {
                resetIds(child);
            } else if (child instanceof DsfrColumnGroup) {
                restoreGroupState(context, child);
            }
        }
    }

    // ------------------------------------------------------------------ field state of the column groups

    /** Field state of a row: submitted value, local value, valid, localValueSet. */
    private record FieldState(Object submitted, Object local, boolean valid, boolean localSet) {
    }

    /**
     * Field client id (with row index) to state, for the fields of the column groups of the body: UIData
     * keeps the state of its column children only. Kept for the request.
     */
    private transient Map<String, FieldState> groupStates;

    private Map<String, FieldState> groupStates() {
        if (groupStates == null) {
            groupStates = new HashMap<>();
        }
        return groupStates;
    }

    private void saveGroupState(FacesContext context, UIComponent component) {
        if (component instanceof EditableValueHolder field) {
            groupStates().put(component.getClientId(context), new FieldState(field.getSubmittedValue(),
                    field.getLocalValue(), field.isValid(), field.isLocalValueSet()));
        }
        if (component instanceof UIData) {
            return; // nested UIData keep their own state
        }
        for (UIComponent facet : component.getFacets().values()) {
            saveGroupState(context, facet);
        }
        for (UIComponent child : component.getChildren()) {
            saveGroupState(context, child);
        }
    }

    /** Resets the client id (it contains the row index) and restores the fields of the new row. */
    private void restoreGroupState(FacesContext context, UIComponent component) {
        component.setId(component.getId());
        if (component instanceof EditableValueHolder field) {
            FieldState state = groupStates().get(component.getClientId(context));
            field.setSubmittedValue(state == null ? null : state.submitted());
            field.setValue(state == null ? null : state.local());
            field.setValid(state == null || state.valid());
            field.setLocalValueSet(state != null && state.localSet());
        }
        if (component instanceof UIData) {
            resetIds(component);
            return;
        }
        for (UIComponent facet : component.getFacets().values()) {
            restoreGroupState(context, facet);
        }
        for (UIComponent child : component.getChildren()) {
            restoreGroupState(context, child);
        }
    }

    // ------------------------------------------------------------------ sub-tables and column groups

    /** Rendered {@code dsfr:columnGroup} children (column groups of the body). */
    public List<DsfrColumnGroup> getColumnGroups() {
        List<DsfrColumnGroup> result = new ArrayList<>();
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrColumnGroup group && group.isRendered()) {
                result.add(group);
            }
        }
        return result;
    }

    /** Rendered {@code dsfr:collapsibleSubTable} children. */
    public List<DsfrCollapsibleSubTable> getSubTables() {
        List<DsfrCollapsibleSubTable> result = new ArrayList<>();
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrCollapsibleSubTable sub && sub.isRendered()) {
                result.add(sub);
            }
        }
        return result;
    }

    @Override
    public void processDecodes(FacesContext context) {
        // before the decode of the table itself, which may change the sort order (rows in the rendered order)
        processRowExtras(context, PhaseId.APPLY_REQUEST_VALUES);
        super.processDecodes(context);
    }

    @Override
    public void processValidators(FacesContext context) {
        super.processValidators(context);
        processRowExtras(context, PhaseId.PROCESS_VALIDATIONS);
    }

    @Override
    public void processUpdates(FacesContext context) {
        super.processUpdates(context);
        processRowExtras(context, PhaseId.UPDATE_MODEL_VALUES);
    }

    /**
     * UIData processes its columns only: the children of the columns of the column groups, then the sub-tables
     * (UIData themselves, iterating their own rows) are processed here for each row of the current page, after
     * the columns.
     */
    private void processRowExtras(FacesContext context, PhaseId phase) {
        if (!isRendered()) {
            return;
        }
        List<DsfrCollapsibleSubTable> subTables = getSubTables();
        List<UIComponent> groupContent = new ArrayList<>();
        for (DsfrColumnGroup group : getColumnGroups()) {
            for (UIComponent groupChild : group.getChildren()) {
                if (groupChild instanceof UIColumn column && column.isRendered()) {
                    groupContent.addAll(column.getChildren());
                }
            }
        }
        if (subTables.isEmpty() && groupContent.isEmpty()) {
            return;
        }
        int saved = getRowIndex();
        pushComponentToEL(context, this);
        try {
            int first = getFirst();
            int rows = getRows();
            for (int i = first; rows <= 0 || i < first + rows; i++) {
                setRowIndex(i);
                if (!isRowAvailable()) {
                    break;
                }
                List<UIComponent> processed = new ArrayList<>(groupContent);
                processed.addAll(subTables);
                for (UIComponent component : processed) {
                    if (phase == PhaseId.APPLY_REQUEST_VALUES) {
                        component.processDecodes(context);
                    } else if (phase == PhaseId.PROCESS_VALIDATIONS) {
                        component.processValidators(context);
                    } else {
                        component.processUpdates(context);
                    }
                }
            }
        } finally {
            setRowIndex(saved);
            popComponentFromEL(context);
        }
    }

    /**
     * With sub-tables or column groups, a visit as UIData's (the table, its facets, the columns and their
     * facets, then the children of the columns for each row of the current page) that also visits the columns
     * of the column groups and the sub-tables in each row, for partial execute and render of their components.
     * Without them: UIData's.
     */
    @Override
    public boolean visitTree(VisitContext visitContext, VisitCallback callback) {
        if (getSubTables().isEmpty() && getColumnGroups().isEmpty()) {
            return super.visitTree(visitContext, callback);
        }
        if (!isVisitable(visitContext)) {
            return false;
        }
        FacesContext context = visitContext.getFacesContext();
        boolean visitRows = !visitContext.getHints().contains(VisitHint.SKIP_ITERATION);
        int saved = getRowIndex();
        if (visitRows) {
            setRowIndex(-1);
        }
        pushComponentToEL(context, null);
        try {
            VisitResult result = visitContext.invokeVisitCallback(this, callback);
            if (result == VisitResult.COMPLETE) {
                return true;
            }
            if (result == VisitResult.REJECT || visitContext.getSubtreeIdsToVisit(this).isEmpty()) {
                return false;
            }
            for (UIComponent facet : getFacets().values()) {
                if (facet.visitTree(visitContext, callback)) {
                    return true;
                }
            }
            List<UIComponent> rowParents = new ArrayList<>(); // columns (their children) and sub-tables
            for (UIComponent child : getChildren()) {
                if (child instanceof UIColumn column) {
                    if (visitColumn(visitContext, callback, column, rowParents)) {
                        return true;
                    }
                } else if (child instanceof DsfrColumnGroup group && visitable(group, visitContext)) {
                    VisitResult groupResult = visitContext.invokeVisitCallback(group, callback);
                    if (groupResult == VisitResult.COMPLETE) {
                        return true;
                    }
                    if (groupResult == VisitResult.REJECT) {
                        continue;
                    }
                    for (UIComponent groupChild : group.getChildren()) {
                        if (groupChild instanceof UIColumn column
                                && visitColumn(visitContext, callback, column, rowParents)) {
                            return true;
                        }
                    }
                } else if (child instanceof DsfrCollapsibleSubTable) {
                    rowParents.add(child);
                }
            }
            if (!visitRows) {
                return visitRow(visitContext, callback, rowParents);
            }
            int first = getFirst();
            int rows = getRows();
            for (int i = first; rows <= 0 || i < first + rows; i++) {
                setRowIndex(i);
                if (!isRowAvailable()) {
                    break;
                }
                if (visitRow(visitContext, callback, rowParents)) {
                    return true;
                }
            }
            return false;
        } finally {
            popComponentFromEL(context);
            if (visitRows) {
                setRowIndex(saved);
            }
        }
    }

    /**
     * Visits a column and its facets (once, outside the rows), and adds it to the parents of the row content
     * unless rejected. True if the visit is complete.
     */
    private static boolean visitColumn(VisitContext visitContext, VisitCallback callback, UIColumn column,
                                       List<UIComponent> rowParents) {
        if (!visitable(column, visitContext)) {
            return false;
        }
        VisitResult columnResult = visitContext.invokeVisitCallback(column, callback);
        if (columnResult == VisitResult.COMPLETE) {
            return true;
        }
        if (columnResult == VisitResult.REJECT) {
            return false;
        }
        for (UIComponent facet : column.getFacets().values()) {
            if (facet.visitTree(visitContext, callback)) {
                return true;
            }
        }
        rowParents.add(column);
        return false;
    }

    /** UIComponent.isVisitable, which is protected. */
    private static boolean visitable(UIComponent component, VisitContext visitContext) {
        var hints = visitContext.getHints();
        return !(hints.contains(VisitHint.SKIP_UNRENDERED) && !component.isRendered())
                && !(hints.contains(VisitHint.SKIP_TRANSIENT) && component.isTransient());
    }

    private static boolean visitRow(VisitContext visitContext, VisitCallback callback, List<UIComponent> rowParents) {
        for (UIComponent parent : rowParents) {
            if (parent instanceof UIColumn) {
                for (UIComponent child : parent.getChildren()) {
                    if (child.visitTree(visitContext, callback)) {
                        return true;
                    }
                }
            } else if (parent.visitTree(visitContext, callback)) {
                return true;
            }
        }
        return false;
    }

    private static void resetIds(UIComponent component) {
        component.setId(component.getId());
        for (UIComponent facet : component.getFacets().values()) {
            resetIds(facet);
        }
        for (UIComponent child : component.getChildren()) {
            resetIds(child);
        }
    }

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        if (!context.isValidationFailed()) {
            groupStates().clear(); // after a validation failure, the submitted values are shown again
        }
        sortedModel = null; // the data may have changed during invoke application
        super.encodeBegin(context);
    }

    @Override
    protected DataModel getDataModel() {
        DataModel<?> model = super.getDataModel();
        DsfrColumn column = getSortedColumn();
        if (column == null) {
            return model;
        }
        // not the client id: inside the table it contains the current row index
        String key = column.getId() + ":" + column.getSortOrder();
        if (sortedModel != null && sortedSource == model && key.equals(sortedKey)) {
            return sortedModel;
        }
        sortedSource = model;
        sortedKey = key;
        sortedModel = new ListDataModel<>(sort(model, column));
        return sortedModel;
    }

    private List<Object> sort(DataModel<?> model, DsfrColumn column) {
        FacesContext context = FacesContext.getCurrentInstance();
        String var = getVar();
        Map<String, Object> requestMap = context.getExternalContext().getRequestMap();
        Object previous = var == null ? null : requestMap.get(var);
        ValueExpression sortBy = column.getValueExpression("sortBy");

        List<Object[]> keyed = new ArrayList<>();
        int saved = model.getRowIndex();
        try {
            for (int i = 0; ; i++) {
                model.setRowIndex(i);
                if (!model.isRowAvailable()) {
                    break;
                }
                Object row = model.getRowData();
                if (var != null) {
                    requestMap.put(var, row);
                }
                keyed.add(new Object[]{sortBy.getValue(context.getELContext()), row});
            }
        } finally {
            model.setRowIndex(saved);
            if (var != null) {
                if (previous == null) {
                    requestMap.remove(var);
                } else {
                    requestMap.put(var, previous);
                }
            }
        }

        Locale locale = context.getViewRoot() == null ? Locale.FRENCH : context.getViewRoot().getLocale();
        Collator collator = Collator.getInstance(locale);
        Comparator<Object[]> comparator = (a, b) -> compare(a[0], b[0], collator);
        if (DsfrColumn.DESCENDING.equals(column.getSortOrder())) {
            comparator = comparator.reversed();
        }
        keyed.sort(comparator); // stable
        List<Object> rows = new ArrayList<>(keyed.size());
        keyed.forEach(k -> rows.add(k[1]));
        return rows;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compare(Object a, Object b, Collator collator) {
        if (a == b) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        if (a instanceof String sa && b instanceof String sb) {
            return collator.compare(sa, sb);
        }
        if (a instanceof Comparable ca && a.getClass().isInstance(b)) {
            return ca.compareTo(b);
        }
        return collator.compare(a.toString(), b.toString());
    }
}
