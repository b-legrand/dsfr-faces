package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrContextMenu;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * Context menu (same list as the dropdown menu, DSFR beta):
 * <pre>{@code
 * <div id="form-menu" class="dsfr-faces-context-menu" data-dsfr-faces-context-menu="form-pic"
 *      data-show-event="contextmenu" hidden>
 *   <ul class="dsfr-faces-dropdown__list">…</ul>
 * </div>
 * }</pre>
 * dsfr-faces.js opens it at the pointer on {@code showEvent} in the target (data attribute: its client id, or
 * empty for the parent element of the menu), and closes it on Escape, a click outside or on an item.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrContextMenu.RENDERER_TYPE)
public class DsfrContextMenuRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("dsfr-faces-context-menu", str(component, "styleClass")),
                null);
        w.writeAttribute("data-dsfr-faces-context-menu", targetId(context, component), null);
        String event = str(component, "showEvent");
        w.writeAttribute("data-show-event", isBlank(event) ? "contextmenu" : event.replaceFirst("^on", ""), null);
        if (bool(component, "disabled")) {
            w.writeAttribute("data-disabled", "true", null);
        }
        w.writeAttribute("hidden", "hidden", null);
        DsfrDropDownMenuRenderer.writeList(context, w, component);
        w.endElement("div");
    }

    /** Client id of the target ({@code target}, RichFaces lookup), else of the parent component, else "". */
    private static String targetId(FacesContext context, UIComponent component) {
        String target = str(component, "target");
        if (!isBlank(target)) {
            UIComponent found = Components.find(context, component, target);
            return found == null ? target : found.getClientId(context);
        }
        UIComponent parent = component.getParent();
        return parent == null || parent instanceof jakarta.faces.component.UIViewRoot ? "" : parent.getClientId(context);
    }
}
