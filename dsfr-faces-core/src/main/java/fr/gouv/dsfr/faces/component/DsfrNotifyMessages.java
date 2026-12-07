package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIMessages;

/**
 * {@code <dsfr:notifyMessages>}: Faces messages shown as notifications (see {@link DsfrNotify}), one per
 * message, with the DSFR alert of its severity. Replaces {@code rich:notifyMessages}. ajaxRendered by default.
 * Inherits {@code globalOnly}, {@code for}, {@code showSummary}, {@code showDetail} from {@link UIMessages}.
 * <p>
 * Attributes read by the renderer: stayTime, sticky, showCloseButton, escape, stack, styleClass.
 */
@FacesComponent(DsfrNotifyMessages.COMPONENT_TYPE)
public class DsfrNotifyMessages extends UIMessages {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.NotifyMessages";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.NotifyMessagesRenderer";

    public DsfrNotifyMessages() {
        setRendererType(RENDERER_TYPE);
    }

    /** Re-rendered by every ajax request. Default true. */
    public boolean isAjaxRendered() {
        return (Boolean) getStateHelper().eval("ajaxRendered", Boolean.TRUE);
    }

    public void setAjaxRendered(boolean ajaxRendered) {
        getStateHelper().put("ajaxRendered", ajaxRendered);
    }
}
