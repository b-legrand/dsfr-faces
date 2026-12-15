package fr.gouv.dsfr.faces.event;

import jakarta.faces.event.FacesListener;

/**
 * Listener of {@link ItemChangeEvent} ({@code dsfr:itemChangeListener type="…"}); replaces
 * {@code org.richfaces.event.ItemChangeListener}.
 */
public interface ItemChangeListener extends FacesListener {

    void processItemChange(ItemChangeEvent event);
}
