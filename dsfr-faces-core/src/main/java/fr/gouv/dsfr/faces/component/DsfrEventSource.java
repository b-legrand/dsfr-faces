package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;
import jakarta.faces.event.PhaseId;

/**
 * Component accepting the RichFaces listener tags ({@code dsfr:itemChangeListener},
 * {@code dsfr:panelToggleListener}, {@code dsfr:treeToggleListener}, {@code dsfr:treeSelectionChangeListener})
 * and listener attributes ({@code itemChangeListener}, {@code toggleListener}).
 */
public interface DsfrEventSource {

    /** {@code UIComponent.addFacesListener}, which is protected. */
    void addListener(FacesListener listener);

    void removeListener(FacesListener listener);

    /** Listeners of this type ({@code UIComponent.getFacesListeners}, which is protected). */
    FacesListener[] getListeners(Class<? extends FacesListener> type);

    /**
     * Queues a state change event as RichFaces did: broadcast after Apply Request Values if the component
     * is {@code immediate}, after Update Model Values otherwise (the model then holds the submitted values).
     */
    static void queue(UIComponent source, FacesEvent event) {
        Object immediate = source.getAttributes().get("immediate");
        event.setPhaseId(Boolean.TRUE.equals(immediate) || "true".equals(immediate)
                ? PhaseId.APPLY_REQUEST_VALUES : PhaseId.UPDATE_MODEL_VALUES);
        source.queueEvent(event);
    }
}
