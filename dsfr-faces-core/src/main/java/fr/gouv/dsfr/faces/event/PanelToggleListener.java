package fr.gouv.dsfr.faces.event;

import jakarta.faces.event.FacesListener;

/**
 * Listener of {@link PanelToggleEvent} ({@code dsfr:panelToggleListener type="…"}); replaces
 * {@code org.richfaces.event.PanelToggleListener}.
 */
public interface PanelToggleListener extends FacesListener {

    void processPanelToggle(PanelToggleEvent event);
}
