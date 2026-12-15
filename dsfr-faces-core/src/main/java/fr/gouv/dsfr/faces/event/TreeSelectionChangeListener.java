package fr.gouv.dsfr.faces.event;

import jakarta.faces.event.FacesListener;

/**
 * Listener of {@link TreeSelectionChangeEvent} ({@code dsfr:treeSelectionChangeListener type="…"}); replaces
 * {@code org.richfaces.event.TreeSelectionChangeListener}.
 */
public interface TreeSelectionChangeListener extends FacesListener {

    void processTreeSelectionChange(TreeSelectionChangeEvent event);
}
