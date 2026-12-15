package fr.gouv.dsfr.faces.event;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

/**
 * A drop on a {@code dsfr:dropTarget}, passed to its {@code dropListener} (replaces
 * {@code org.richfaces.event.DropEvent}): {@code dragValue} and {@code type} of the {@code dsfr:dragSource}
 * (evaluated in its row), {@code dropValue} of the target.
 */
public class DropEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final transient Object dragValue;
    private final transient Object dropValue;
    private final String dragType;
    private final String dragSourceClientId;

    public DropEvent(UIComponent dropTarget, Object dragValue, Object dropValue, String dragType,
                     String dragSourceClientId) {
        super(dropTarget);
        this.dragValue = dragValue;
        this.dropValue = dropValue;
        this.dragType = dragType;
        this.dragSourceClientId = dragSourceClientId;
    }

    public Object getDragValue() {
        return dragValue;
    }

    public Object getDropValue() {
        return dropValue;
    }

    public String getDragType() {
        return dragType;
    }

    /** Client id of the dsfr:dragSource (in its row). */
    public String getDragSourceClientId() {
        return dragSourceClientId;
    }

    public UIComponent getDropTarget() {
        return getComponent();
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return false;
    }

    @Override
    public void processListener(FacesListener listener) {
        // only the dropListener method expression, called by the drop target
    }
}
