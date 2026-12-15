package fr.gouv.dsfr.faces.event;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

/**
 * A {@code dsfr:collapsiblePanel} opened or closed (replaces {@code org.richfaces.event.PanelToggleEvent}).
 */
public class PanelToggleEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final boolean expanded;

    public PanelToggleEvent(UIComponent panel, boolean expanded) {
        super(panel);
        this.expanded = expanded;
    }

    /** True if the panel has been opened. */
    public boolean getExpanded() {
        return expanded;
    }

    public boolean isExpanded() {
        return expanded;
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return listener instanceof PanelToggleListener;
    }

    @Override
    public void processListener(FacesListener listener) {
        ((PanelToggleListener) listener).processPanelToggle(this);
    }
}
