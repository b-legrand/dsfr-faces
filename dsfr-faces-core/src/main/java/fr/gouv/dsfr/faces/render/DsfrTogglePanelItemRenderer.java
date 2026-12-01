package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrTogglePanel;
import fr.gouv.dsfr.faces.component.DsfrTogglePanelItem;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Objects;

/** {@code <div id data-dsfr-faces-toggle-item="name" [hidden]>children</div>} */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrTogglePanelItem.RENDERER_TYPE)
public class DsfrTogglePanelItemRenderer extends DsfrRendererBase {

    @Override
    public boolean getRendersChildren() {
        return false;
    }

    @Override
    public void encodeBegin(FacesContext context, UIComponent component) throws IOException {
        DsfrTogglePanelItem item = (DsfrTogglePanelItem) component;
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", item);
        w.writeAttribute("id", item.getClientId(context), null);
        attr(w, "class", str(item, "styleClass"));
        w.writeAttribute("data-dsfr-faces-toggle-item", item.getName(), null);
        if (item.getParent() instanceof DsfrTogglePanel panel
                && !Objects.equals(item.getName(), panel.getActiveItem())) {
            w.writeAttribute("hidden", "hidden", null);
        }
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        context.getResponseWriter().endElement("div");
    }
}
