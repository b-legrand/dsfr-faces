package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:panelMenu activeItem="#{…}">}: DSFR side menu ({@code fr-sidemenu}) of
 * {@code dsfr:panelMenuGroup} (collapsible, nested up to three levels) and {@code dsfr:panelMenuItem}.
 * Replaces {@code rich:panelMenu}. The item named {@code activeItem} is marked as the current page and its
 * groups are expanded; clicking an item (server or ajax mode) makes it the active item, written back to the
 * {@code activeItem} expression.
 * <p>
 * Attributes read by the renderer: activeItem, label (title of the menu), mode / itemMode (server, ajax,
 * client: default of the items), styleClass. Icon attributes, {@code groupMode}, {@code expandSingle} are
 * accepted and ignored (groups open and close in the browser).
 */
@FacesComponent(DsfrPanelMenu.COMPONENT_TYPE)
public class DsfrPanelMenu extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.PanelMenu";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.PanelMenuRenderer";
    public static final String GROUP_COMPONENT_TYPE = "fr.gouv.dsfr.PanelMenuGroup";

    public DsfrPanelMenu() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    public String getActiveItem() {
        return (String) getStateHelper().eval("activeItem");
    }

    public void setActiveItem(String activeItem) {
        Expressions.set(this, getStateHelper(), "activeItem", activeItem);
    }
}
