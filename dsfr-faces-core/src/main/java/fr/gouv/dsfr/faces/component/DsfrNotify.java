package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:notify summary="…" detail="…">}: a notification (DSFR alert in a stack fixed on the screen),
 * shown each time the component is rendered: on page load, and when an ajax request renders it. Replaces
 * {@code rich:notify}.
 * <p>
 * Attributes read by the renderer: summary, detail, severity (info (default), success, warning, error),
 * stayTime (ms, default 8000), sticky (no automatic close), showCloseButton (default true), escape (default
 * true; {@code false}: summary and detail written as HTML), stack (id of a {@code dsfr:notifyStack}; also
 * when nested in one; default: a stack at the top right), styleClass. {@code nonblocking},
 * {@code nonblockingOpacity}, {@code showShadow} are accepted and ignored.
 */
@FacesComponent(DsfrNotify.COMPONENT_TYPE)
public class DsfrNotify extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Notify";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.NotifyRenderer";

    public DsfrNotify() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
