package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/** {@code <dsfr:menuSeparator/>}: separator line in a {@code dsfr:dropDownMenu}. Replaces {@code rich:menuSeparator}. */
@FacesComponent(DsfrDropDownMenu.SEPARATOR_COMPONENT_TYPE)
public class DsfrMenuSeparator extends UIComponentBase {

    public DsfrMenuSeparator() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
