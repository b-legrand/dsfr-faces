package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrTooltip;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <span id="form-tip" class="fr-tooltip fr-placement" role="tooltip" data-dsfr-faces-tooltip="form-target">…</span>
 * }</pre>
 * {@code data-dsfr-faces-tooltip}: client id of the {@code target}; empty: the parent element in the page.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrTooltip.RENDERER_TYPE)
public class DsfrTooltipRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String element = "block".equals(str(component, "layout")) ? "div" : "span";
        String targetId = str(component, "target");
        String target = "";
        if (!isBlank(targetId)) {
            UIComponent found = Components.find(context, component, targetId);
            target = found == null ? targetId : found.getClientId(context);
        }
        ResponseWriter w = context.getResponseWriter();
        w.startElement(element, component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("fr-tooltip fr-placement", str(component, "styleClass")), null);
        w.writeAttribute("role", "tooltip", null);
        w.writeAttribute("data-dsfr-faces-tooltip", target, null);
        boolean children = false;
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
                children = true;
            }
        }
        if (!children) {
            String value = str(component, "value");
            if (value != null) {
                w.writeText(value, null);
            }
        }
        w.endElement(element);
    }
}
