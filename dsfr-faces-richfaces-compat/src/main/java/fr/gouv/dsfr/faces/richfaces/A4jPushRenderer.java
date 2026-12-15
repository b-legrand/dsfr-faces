package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.render.DsfrRendererBase;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIWebsocket;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <span id="form-push" hidden data-a4j-push data-ondataavailable="…" data-onsubscribed="…" data-onerror="…">
 *   <script>faces.push.init('form-push_ws', …)</script>  <!-- standard websocket renderer -->
 * </span>
 * }</pre>
 * The websocket callbacks call {@code RichFaces.push.event(id, name, data)} (richfaces.js), which runs the data
 * attribute of the event with the span as {@code this} and {@code event.rf.data}.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = A4jPush.RENDERER_TYPE)
public class A4jPushRenderer extends DsfrRendererBase {

    @Override
    public void decode(FacesContext context, UIComponent component) {
        decodeBehaviors(context, component);
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        ResponseWriter w = context.getResponseWriter();
        w.startElement("span", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("hidden", "hidden", null);
        w.writeAttribute("data-a4j-push", "", null);
        attr(w, "data-ondataavailable", script(str(component, "ondataavailable"),
                behaviorScript(context, component, "dataavailable", id)));
        attr(w, "data-onsubscribed", script(str(component, "onsubscribed"),
                behaviorScript(context, component, "subscribed", id)));
        attr(w, "data-onerror", script(str(component, "onerror"), behaviorScript(context, component, "error", id)));
        String call = "RichFaces.push.event(" + jsString(id) + ",";
        for (UIComponent child : component.getChildren()) {
            if (child instanceof UIWebsocket websocket) {
                websocket.setOnopen("function(channel){" + call + "'subscribed',null);}");
                websocket.setOnmessage("function(message,channel,event){" + call + "'dataavailable',message);}");
                websocket.setOnerror("function(code,channel,event){" + call + "'error',code);}");
                websocket.encodeAll(context);
            }
        }
        w.endElement("span");
    }

    private static String script(String user, String behaviors) {
        if (isBlank(user)) {
            return behaviors;
        }
        return isBlank(behaviors) ? user : user + "\n;" + behaviors;
    }
}
