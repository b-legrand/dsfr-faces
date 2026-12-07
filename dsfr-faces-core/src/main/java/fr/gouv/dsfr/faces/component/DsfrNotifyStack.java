package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:notifyStack position="bottomRight">}: where the notifications go (fixed on the screen).
 * Replaces {@code rich:notifyStack}. Notifications refer to it with {@code stack="id"}, or are nested in it.
 * <p>
 * Attributes read by the renderer: position (topRight (default), topLeft, bottomRight, bottomLeft),
 * direction (vertical (default), horizontal), method (first (default): new notifications on top, last),
 * styleClass.
 */
@FacesComponent(DsfrNotifyStack.COMPONENT_TYPE)
public class DsfrNotifyStack extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.NotifyStack";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.NotifyStackRenderer";

    public DsfrNotifyStack() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
