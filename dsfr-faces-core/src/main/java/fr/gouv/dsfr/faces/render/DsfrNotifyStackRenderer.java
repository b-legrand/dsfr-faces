package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrNotifyStack;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Map;

/**
 * <pre>{@code
 * <div id="form-stack" class="dsfr-faces-notify-stack dsfr-faces-notify-stack--bottom-right" data-method="first">
 *   <div class="dsfr-faces-notify-stack__items" aria-live="polite"></div>   (notifications, added by dsfr-faces.js)
 *   nested dsfr:notify placeholders (hidden)
 * </div>
 * }</pre>
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrNotifyStack.RENDERER_TYPE)
public class DsfrNotifyStackRenderer extends DsfrRendererBase {

    private static final Map<String, String> POSITIONS = Map.of("topRight", "top-right", "topLeft", "top-left",
            "bottomRight", "bottom-right", "bottomLeft", "bottom-left");

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String position = POSITIONS.getOrDefault(String.valueOf(str(component, "position")), "top-right");
        w.startElement("div", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("dsfr-faces-notify-stack", "dsfr-faces-notify-stack--" + position,
                "horizontal".equals(str(component, "direction")) ? "dsfr-faces-notify-stack--horizontal" : null,
                str(component, "styleClass")), null);
        w.writeAttribute("data-method", "last".equals(str(component, "method")) ? "last" : "first", null);
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-notify-stack__items", null);
        w.writeAttribute("aria-live", "polite", null);
        w.endElement("div");
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
            }
        }
        w.endElement("div");
    }
}
