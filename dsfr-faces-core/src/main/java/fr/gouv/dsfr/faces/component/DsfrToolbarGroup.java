package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/** {@code <dsfr:toolbarGroup location="right">}: group of a {@link DsfrToolbar}. */
@FacesComponent(DsfrToolbarGroup.COMPONENT_TYPE)
public class DsfrToolbarGroup extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.ToolbarGroup";

    public DsfrToolbarGroup() {
        setRendererType(DsfrToolbar.RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
