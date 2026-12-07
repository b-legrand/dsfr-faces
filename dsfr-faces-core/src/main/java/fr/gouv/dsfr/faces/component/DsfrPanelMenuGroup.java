package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:panelMenuGroup label="…">}: collapsible group of a {@code dsfr:panelMenu}, rendered by the menu.
 * Expanded when {@code expanded="true"} or when it contains the active item. Replaces {@code rich:panelMenuGroup}.
 */
@FacesComponent(DsfrPanelMenu.GROUP_COMPONENT_TYPE)
public class DsfrPanelMenuGroup extends UIComponentBase {

    public DsfrPanelMenuGroup() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
