package fr.gouv.dsfr.faces.event;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

/**
 * A node of a {@code dsfr:tree} opened or closed (replaces {@code org.richfaces.event.TreeToggleEvent}). The
 * source is the tree; while the listeners run, the row of the node is current ({@code var} of the tree,
 * {@code getRowData()}).
 */
public class TreeToggleEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final String rowKey;
    private final boolean expanded;

    public TreeToggleEvent(UIComponent tree, String rowKey, boolean expanded) {
        super(tree);
        this.rowKey = rowKey;
        this.expanded = expanded;
    }

    /** Key of the node ("0.1.2", position of the node at each level), for {@code DsfrTree.setRowKey}. */
    public Object getRowKey() {
        return rowKey;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public boolean isCollapsed() {
        return !expanded;
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return listener instanceof TreeToggleListener;
    }

    @Override
    public void processListener(FacesListener listener) {
        ((TreeToggleListener) listener).processTreeToggle(this);
    }
}
