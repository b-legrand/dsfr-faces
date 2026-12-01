package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:togglePanelItem name="…">}: an item of {@code dsfr:togglePanel}. Replaces
 * {@code rich:togglePanelItem}. Without {@code name}, the item's id is its name.
 */
@FacesComponent(DsfrTogglePanelItem.COMPONENT_TYPE)
public class DsfrTogglePanelItem extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.TogglePanelItem";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.TogglePanelItemRenderer";

    public DsfrTogglePanelItem() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    public String getName() {
        String name = (String) getStateHelper().eval("name");
        return name == null || name.isBlank() ? getId() : name;
    }

    public void setName(String name) {
        getStateHelper().put("name", name);
    }
}
