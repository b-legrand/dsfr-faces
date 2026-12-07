package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrNotifyMessages;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIMessages;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** One notification per Faces message; see {@link DsfrNotifyRendererBase}. */
@FacesRenderer(componentFamily = UIMessages.COMPONENT_FAMILY, rendererType = DsfrNotifyMessages.RENDERER_TYPE)
public class DsfrNotifyMessagesRenderer extends DsfrNotifyRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIMessages messages = (UIMessages) component;
        ResponseWriter w = context.getResponseWriter();
        startPlaceholder(context, component);
        for (FacesMessage message : messagesToRender(context, messages)) {
            if (!messages.isRedisplay() && message.isRendered()) {
                continue;
            }
            String summary = messages.isShowSummary() ? message.getSummary() : null;
            String detail = messages.isShowDetail() ? message.getDetail() : null;
            if (Objects.equals(summary, detail)) {
                detail = null;
            }
            writeAlert(w, component, severity(message), summary, detail);
            message.rendered();
        }
        w.endElement("div");
    }

    private static List<FacesMessage> messagesToRender(FacesContext context, UIMessages messages) {
        if (messages.isGlobalOnly()) {
            return context.getMessageList(null);
        }
        String forId = messages.getFor();
        if (!isBlank(forId)) {
            UIComponent target = Components.find(context, messages, forId);
            return target == null ? List.of() : context.getMessageList(target.getClientId(context));
        }
        return context.getMessageList();
    }
}
