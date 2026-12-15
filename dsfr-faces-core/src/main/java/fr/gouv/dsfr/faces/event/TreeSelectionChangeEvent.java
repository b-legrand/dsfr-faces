package fr.gouv.dsfr.faces.event;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

import java.util.Collection;
import java.util.List;

/**
 * Selection change of a {@code dsfr:tree}, passed to its {@code selectionChangeListener} and
 * {@code dsfr:treeSelectionChangeListener} (replaces
 * {@code org.richfaces.event.TreeSelectionChangeEvent}). Selections: row keys of the tree (at most one), to
 * use with {@code DsfrTree.setRowKey(key)} then {@code getRowData()}.
 */
public class TreeSelectionChangeEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final List<Object> oldSelection;
    private final List<Object> newSelection;

    public TreeSelectionChangeEvent(UIComponent component, Collection<Object> oldSelection,
                                    Collection<Object> newSelection) {
        super(component);
        this.oldSelection = List.copyOf(oldSelection);
        this.newSelection = List.copyOf(newSelection);
    }

    public Collection<Object> getOldSelection() {
        return oldSelection;
    }

    public Collection<Object> getNewSelection() {
        return newSelection;
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return listener instanceof TreeSelectionChangeListener;
    }

    @Override
    public void processListener(FacesListener listener) {
        ((TreeSelectionChangeListener) listener).processTreeSelectionChange(this);
    }
}
