package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:menuGroup label="Enregistrer sous…">}: group of items in a {@code dsfr:dropDownMenu}, rendered
 * by the menu as a label followed by its items (the DSFR menu has no sub-menus). Replaces {@code rich:menuGroup}.
 */
@FacesComponent(DsfrDropDownMenu.GROUP_COMPONENT_TYPE)
public class DsfrMenuGroup extends UIComponentBase {

    public DsfrMenuGroup() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
