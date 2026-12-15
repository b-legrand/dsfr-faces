package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrDragIndicator;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/** {@code <div id="ind" class="dsfr-faces-drag-indicator" aria-hidden="true">…</div>}, out of the screen. */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrDragIndicator.RENDERER_TYPE)
public class DsfrDragIndicatorRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("dsfr-faces-drag-indicator", str(component, "styleClass")), null);
        w.writeAttribute("aria-hidden", "true", null);
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
            }
        }
        w.endElement("div");
    }
}
