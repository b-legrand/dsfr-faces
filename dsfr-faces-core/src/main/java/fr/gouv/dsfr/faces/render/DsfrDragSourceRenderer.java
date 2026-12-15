package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrDragSource;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * {@code <span id="form-src-0-ds" hidden data-dsfr-faces-drag-source="php" data-indicator="ind"></span>}:
 * dsfr-faces.js makes the parent element draggable and focusable.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrDragSource.RENDERER_TYPE)
public class DsfrDragSourceRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        if (bool(component, "disabled")) {
            return;
        }
        ResponseWriter w = context.getResponseWriter();
        w.startElement("span", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("hidden", "hidden", null);
        String type = str(component, "type");
        w.writeAttribute("data-dsfr-faces-drag-source", type == null ? "" : type, null);
        String indicator = str(component, "dragIndicator");
        if (!isBlank(indicator)) {
            UIComponent found = Components.find(context, component, indicator);
            w.writeAttribute("data-indicator", found == null ? indicator : found.getClientId(context), null);
        }
        w.endElement("span");
    }
}
