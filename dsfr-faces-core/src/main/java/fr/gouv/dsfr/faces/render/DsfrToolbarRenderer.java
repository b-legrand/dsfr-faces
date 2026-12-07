package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrToolbar;
import fr.gouv.dsfr.faces.component.DsfrToolbarGroup;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <div id="form-bar" class="dsfr-faces-toolbar">
 *   <div class="dsfr-faces-toolbar__group">…</div>
 *   <div class="dsfr-faces-toolbar__group dsfr-faces-toolbar__group--right">…</div>
 * </div>
 * }</pre>
 * Used for both the toolbar and its groups. The id is written only when set in the page.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrToolbar.RENDERER_TYPE)
public class DsfrToolbarRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        boolean group = component instanceof DsfrToolbarGroup;
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        String id = component.getId();
        if (id != null && !id.startsWith(jakarta.faces.component.UIViewRoot.UNIQUE_ID_PREFIX)) {
            w.writeAttribute("id", component.getClientId(context), null);
        }
        w.writeAttribute("class", group
                ? classes("dsfr-faces-toolbar__group",
                        "right".equals(str(component, "location")) ? "dsfr-faces-toolbar__group--right" : null,
                        str(component, "styleClass"))
                : classes("dsfr-faces-toolbar", str(component, "styleClass")), null);
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
            }
        }
        w.endElement("div");
    }
}
