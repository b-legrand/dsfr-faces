package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrTogglePanel;
import fr.gouv.dsfr.faces.event.ItemChangeListener;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Objects;

/**
 * <pre>{@code
 * <div id="form-panel" class="dsfr-faces-toggle-panel" data-dsfr-faces-toggle-panel="false">
 *   <input type="hidden" id="form-panel-active" name="form-panel-active" value="b">
 *   <div id="form-a" data-dsfr-faces-toggle-item="a" hidden>…</div>
 *   <div id="form-b" data-dsfr-faces-toggle-item="b">…</div>
 * </div>
 * }</pre>
 * {@code data-dsfr-faces-toggle-panel} holds {@code cycledSwitching}. The hidden field holds the active item,
 * updated by {@code switchToItem} (dsfr-faces.js) and read back on decode.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrTogglePanel.RENDERER_TYPE)
public class DsfrTogglePanelRenderer extends DsfrRendererBase {

    static String hiddenId(FacesContext context, UIComponent panel) {
        return panel.getClientId(context) + "-active";
    }

    @Override
    public void decode(FacesContext context, UIComponent component) {
        String active = context.getExternalContext().getRequestParameterMap().get(hiddenId(context, component));
        DsfrTogglePanel panel = (DsfrTogglePanel) component;
        String old = panel.getActiveItem();
        if (active != null && !active.isEmpty() && !Objects.equals(active, old)) {
            panel.setActiveItem(active);
            itemChanged(panel, old, active);
        }
    }

    @Override
    public boolean getRendersChildren() {
        return false;
    }

    @Override
    public void encodeBegin(FacesContext context, UIComponent component) throws IOException {
        DsfrTogglePanel panel = (DsfrTogglePanel) component;
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", panel);
        w.writeAttribute("id", panel.getClientId(context), null);
        w.writeAttribute("class", classes("dsfr-faces-toggle-panel", str(panel, "styleClass")), null);
        w.writeAttribute("data-dsfr-faces-toggle-panel", String.valueOf(bool(panel, "cycledSwitching")), null);
        attr(w, "data-dsfr-faces-notify", notifyRender(context, panel, "switchType",
                panel.getListeners(ItemChangeListener.class).length > 0));
        String hidden = hiddenId(context, panel);
        w.startElement("input", null);
        w.writeAttribute("type", "hidden", null);
        w.writeAttribute("id", hidden, null);
        w.writeAttribute("name", hidden, null);
        String active = panel.getActiveItem();
        w.writeAttribute("value", active == null ? "" : active, null);
        w.endElement("input");
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        context.getResponseWriter().endElement("div");
    }
}
