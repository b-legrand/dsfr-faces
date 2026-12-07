package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.PartialViewContext;
import jakarta.faces.event.AbortProcessingException;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.FacesEvent;

/**
 * {@code <dsfr:panelMenuItem label="…" name="…">}: item of a {@code dsfr:panelMenu} (link
 * {@code fr-sidemenu__link}). Replaces {@code rich:panelMenuItem}. Same behavior as {@code dsfr:menuItem};
 * when activated, it becomes the {@code activeItem} of the menu (re-rendered on ajax requests). {@code name} defaults to the id.
 */
@FacesComponent(DsfrPanelMenuItem.COMPONENT_TYPE)
public class DsfrPanelMenuItem extends DsfrMenuItem {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.PanelMenuItem";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.PanelMenuItemRenderer";

    public DsfrPanelMenuItem() {
        setRendererType(RENDERER_TYPE);
    }

    public String getName() {
        String name = (String) getStateHelper().eval("name");
        return name == null || name.isBlank() ? getId() : name;
    }

    public void setName(String name) {
        getStateHelper().put("name", name);
    }

    /** The enclosing menu, or null. */
    public DsfrPanelMenu getPanelMenu() {
        for (UIComponent parent = getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof DsfrPanelMenu menu) {
                return menu;
            }
        }
        return null;
    }

    @Override
    public void broadcast(FacesEvent event) throws AbortProcessingException {
        if (event instanceof ActionEvent) {
            DsfrPanelMenu menu = getPanelMenu();
            if (menu != null) {
                menu.setActiveItem(getName());
                // ajax: the menu is re-rendered with its new active item
                PartialViewContext partial = getFacesContext().getPartialViewContext();
                if (partial.isAjaxRequest() && !partial.isRenderAll()) {
                    partial.getRenderIds().add(menu.getClientId(getFacesContext()));
                }
            }
        }
        super.broadcast(event);
    }
}
