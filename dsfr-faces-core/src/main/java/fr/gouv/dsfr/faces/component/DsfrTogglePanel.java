package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.event.FacesListener;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code <dsfr:togglePanel>}: shows one {@code dsfr:togglePanelItem} at a time, switched by
 * {@code rich:toggleControl} or the JavaScript API ({@code switchToItem('name' | '@first' | '@prev' |
 * '@next' | '@last')}). Replaces {@code rich:togglePanel}; no DSFR equivalent, so no DSFR styling. Every item
 * is rendered and switched in the browser ({@code switchType} ajax / server are not supported). The active
 * item ({@code activeItem}) is kept across requests through a hidden field and written back to its value
 * expression if any.
 * <p>
 * Attributes read by the renderer: cycledSwitching, styleClass.
 */
@FacesComponent(DsfrTogglePanel.COMPONENT_TYPE)
public class DsfrTogglePanel extends UIComponentBase implements DsfrEventSource {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.TogglePanel";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.TogglePanelRenderer";

    public DsfrTogglePanel() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    /** Name of the active item; the first rendered item if not set. */
    public String getActiveItem() {
        String active = (String) getStateHelper().eval("activeItem");
        if (active != null) {
            return active;
        }
        List<DsfrTogglePanelItem> items = getItems();
        return items.isEmpty() ? null : items.get(0).getName();
    }

    public void setActiveItem(String activeItem) {
        Expressions.set(this, getStateHelper(), "activeItem", activeItem);
    }

    /** Rendered items, in order. */
    public List<DsfrTogglePanelItem> getItems() {
        List<DsfrTogglePanelItem> items = new ArrayList<>();
        for (UIComponent child : getChildren()) {
            if (child instanceof DsfrTogglePanelItem item && item.isRendered()) {
                items.add(item);
            }
        }
        return items;
    }

    // ------------------------------------------------------------------ listeners (DsfrEventSource)

    @Override
    public void addListener(FacesListener listener) {
        addFacesListener(listener);
    }

    @Override
    public void removeListener(FacesListener listener) {
        removeFacesListener(listener);
    }

    @Override
    public FacesListener[] getListeners(Class<? extends FacesListener> type) {
        return getFacesListeners(type);
    }
}
