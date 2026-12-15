package fr.gouv.dsfr.faces.event;

import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;

/**
 * Change of the active item of a {@code dsfr:tabPanel}, {@code dsfr:togglePanel} or {@code dsfr:accordion}
 * (replaces {@code org.richfaces.event.ItemChangeEvent}). Items are designated by their name; the item
 * components are those found among the children of the panel (null if not found).
 */
public class ItemChangeEvent extends FacesEvent {

    private static final long serialVersionUID = 1L;

    private final String oldItemName;
    private final String newItemName;
    private final transient UIComponent oldItem;
    private final transient UIComponent newItem;

    public ItemChangeEvent(UIComponent panel, String oldItemName, UIComponent oldItem, String newItemName,
                           UIComponent newItem) {
        super(panel);
        this.oldItemName = oldItemName;
        this.oldItem = oldItem;
        this.newItemName = newItemName;
        this.newItem = newItem;
    }

    public String getOldItemName() {
        return oldItemName;
    }

    public String getNewItemName() {
        return newItemName;
    }

    public UIComponent getOldItem() {
        return oldItem;
    }

    public UIComponent getNewItem() {
        return newItem;
    }

    @Override
    public boolean isAppropriateListener(FacesListener listener) {
        return listener instanceof ItemChangeListener;
    }

    @Override
    public void processListener(FacesListener listener) {
        ((ItemChangeListener) listener).processItemChange(this);
    }
}
