package fr.gouv.dsfr.faces.event;

import jakarta.faces.event.FacesListener;

/**
 * Listener of {@link TreeToggleEvent} ({@code dsfr:treeToggleListener type="…"}); replaces
 * {@code org.richfaces.event.TreeToggleListener}.
 */
public interface TreeToggleListener extends FacesListener {

    void processTreeToggle(TreeToggleEvent event);
}
