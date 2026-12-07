package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.EditableValueHolder;
import jakarta.faces.component.UIColumn;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.component.visit.VisitCallback;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.PhaseId;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * {@code UIData} whose children are the content of each row ({@code dsfr:list}, {@code dsfr:dataGrid}), as
 * {@code rich:list} / {@code rich:dataGrid}, instead of {@code UIColumn} children. {@code UIData} only
 * iterates columns: here every other child is also processed for each row (decode, validation, model update,
 * tree visit for partial execute / render), gets its client id per row, and keeps the state of its fields per
 * row (submitted value, local value, validity). {@code rowKeyVar}: request variable holding the row index.
 */
public abstract class DsfrRowsData extends UIData {

    /** Field state of a row: submitted value, local value, valid, localValueSet. */
    private record FieldState(Object submitted, Object local, boolean valid, boolean localSet)
            implements java.io.Serializable {
    }

    /** Field client id (with row index) to state, kept for the request. */
    private transient Map<String, FieldState> rowStates;

    private Map<String, FieldState> rowStates() {
        if (rowStates == null) {
            rowStates = new HashMap<>();
        }
        return rowStates;
    }

    @Override
    public void setRowIndex(int rowIndex) {
        FacesContext context = getFacesContext();
        forEachRowChild(child -> saveState(context, child));
        super.setRowIndex(rowIndex);
        forEachRowChild(child -> restoreState(context, child));
        // RichFaces rowKeyVar: request variable holding the row index
        Object rowKeyVar = getAttributes().get("rowKeyVar");
        if (rowKeyVar != null && context != null) {
            if (rowIndex >= 0) {
                context.getExternalContext().getRequestMap().put(rowKeyVar.toString(), rowIndex);
            } else {
                context.getExternalContext().getRequestMap().remove(rowKeyVar.toString());
            }
        }
    }

    @Override
    public void encodeBegin(FacesContext context) throws IOException {
        if (!context.isValidationFailed()) {
            rowStates().clear();
        }
        super.encodeBegin(context);
    }

    // ------------------------------------------------------------------ lifecycle phases

    @Override
    public void processDecodes(FacesContext context) {
        if (!isRendered()) {
            return;
        }
        super.processDecodes(context);
        iterateRows(context, PhaseId.APPLY_REQUEST_VALUES);
    }

    @Override
    public void processValidators(FacesContext context) {
        if (!isRendered()) {
            return;
        }
        super.processValidators(context);
        iterateRows(context, PhaseId.PROCESS_VALIDATIONS);
    }

    @Override
    public void processUpdates(FacesContext context) {
        if (!isRendered()) {
            return;
        }
        super.processUpdates(context);
        iterateRows(context, PhaseId.UPDATE_MODEL_VALUES);
    }

    /** Rows of the current page, as UIData does for its columns. */
    private void iterateRows(FacesContext context, PhaseId phase) {
        if (!hasRowChildren()) {
            return;
        }
        int saved = getRowIndex();
        try {
            int rows = getRows();
            for (int i = getFirst(); rows <= 0 || i < getFirst() + rows; i++) {
                setRowIndex(i);
                if (!isRowAvailable()) {
                    break;
                }
                for (UIComponent child : getChildren()) {
                    if (child instanceof UIColumn || !child.isRendered()) {
                        continue;
                    }
                    if (phase == PhaseId.APPLY_REQUEST_VALUES) {
                        child.processDecodes(context);
                    } else if (phase == PhaseId.PROCESS_VALIDATIONS) {
                        child.processValidators(context);
                    } else {
                        child.processUpdates(context);
                    }
                }
            }
        } finally {
            setRowIndex(saved);
        }
    }

    // ------------------------------------------------------------------ tree visit (partial execute / render)

    /**
     * As UIData, with every child visited for each row of the current page (or once without row with
     * {@code SKIP_ITERATION}).
     */
    @Override
    public boolean visitTree(VisitContext visitContext, VisitCallback callback) {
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
            if (!visitRows) {
                return visitRowChildren(visitContext, callback);
            }
            int rows = getRows();
            for (int i = getFirst(); rows <= 0 || i < getFirst() + rows; i++) {
                setRowIndex(i);
                if (!isRowAvailable()) {
                    break;
                }
                if (visitRowChildren(visitContext, callback)) {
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

    private boolean visitRowChildren(VisitContext visitContext, VisitCallback callback) {
        for (UIComponent child : getChildren()) {
            if (child.visitTree(visitContext, callback)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ per-row state

    private boolean hasRowChildren() {
        for (UIComponent child : getChildren()) {
            if (!(child instanceof UIColumn)) {
                return true;
            }
        }
        return false;
    }

    private void forEachRowChild(java.util.function.Consumer<UIComponent> action) {
        if (getChildCount() == 0) {
            return;
        }
        for (UIComponent child : getChildren()) {
            if (!(child instanceof UIColumn)) {
                action.accept(child);
            }
        }
    }

    /** Saves the fields of the subtree (nested UIData keep their own state). */
    private void saveState(FacesContext context, UIComponent component) {
        if (component instanceof EditableValueHolder field) {
            rowStates().put(component.getClientId(context), new FieldState(field.getSubmittedValue(),
                    field.getLocalValue(), field.isValid(), field.isLocalValueSet()));
        }
        if (component instanceof UIData) {
            return;
        }
        for (UIComponent facet : component.getFacets().values()) {
            saveState(context, facet);
        }
        for (UIComponent child : component.getChildren()) {
            saveState(context, child);
        }
    }

    /** Resets the client id (it contains the row index) and restores the fields of the new row. */
    private void restoreState(FacesContext context, UIComponent component) {
        component.setId(component.getId());
        if (component instanceof EditableValueHolder field) {
            FieldState state = rowStates().get(component.getClientId(context));
            field.setSubmittedValue(state == null ? null : state.submitted());
            field.setValue(state == null ? null : state.local());
            field.setValid(state == null || state.valid());
            field.setLocalValueSet(state != null && state.localSet());
        }
        if (component instanceof UIData) {
            return;
        }
        for (UIComponent facet : component.getFacets().values()) {
            restoreState(context, facet);
        }
        for (UIComponent child : component.getChildren()) {
            restoreState(context, child);
        }
    }
}
