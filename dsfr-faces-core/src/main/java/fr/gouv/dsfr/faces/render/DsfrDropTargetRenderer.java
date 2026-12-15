package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrDropTarget;
import fr.gouv.dsfr.faces.event.DropEvent;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.behavior.ClientBehaviorContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.event.PhaseId;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * {@code <span id="form-php" hidden data-dsfr-faces-drop-target="php" data-render="form-phptable form-src"
 * data-execute="" data-label="…"></span>}: dsfr-faces.js makes the parent element a drop zone and sends, on a
 * drop, an ajax request with this element as source and the client id of the drag source as parameter
 * {@value #DRAG_PARAM}.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrDropTarget.RENDERER_TYPE)
public class DsfrDropTargetRenderer extends DsfrRendererBase {

    static final String DRAG_PARAM = "fr.gouv.dsfr.drag";

    @Override
    public void decode(FacesContext context, UIComponent component) {
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        String id = component.getClientId(context);
        String dragId = params.get(DRAG_PARAM);
        if (dragId == null || !id.equals(params.get(ClientBehaviorContext.BEHAVIOR_SOURCE_PARAM_NAME))) {
            return;
        }
        Object[] drag = new Object[2];
        context.getViewRoot().invokeOnComponent(context, dragId, (ctx, source) -> {
            drag[0] = source.getAttributes().get("dragValue");
            drag[1] = source.getAttributes().get("type");
        });
        DropEvent event = new DropEvent(component, drag[0], component.getAttributes().get("dropValue"),
                drag[1] == null ? null : drag[1].toString(), dragId);
        event.setPhaseId(bool(component, "immediate") ? PhaseId.APPLY_REQUEST_VALUES : PhaseId.INVOKE_APPLICATION);
        component.queueEvent(event);
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("span", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("hidden", "hidden", null);
        String accepted = str(component, "acceptedTypes");
        w.writeAttribute("data-dsfr-faces-drop-target", accepted == null ? "" : accepted, null);
        w.writeAttribute("data-render", ids(context, component, str(component, "render")), null);
        attr(w, "data-execute", ids(context, component, str(component, "execute")));
        attr(w, "data-oncomplete", str(component, "oncomplete"));
        attr(w, "data-label", str(component, "label"));
        w.endElement("span");
    }

    /** Ids separated by commas or spaces, resolved as RichFaces does; keywords (@form…) kept. */
    private static String ids(FacesContext context, UIComponent from, String ids) {
        if (isBlank(ids)) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String id : ids.trim().split("[\\s,]+")) {
            if (id.startsWith("@")) {
                result.add(id);
            } else if (!id.isEmpty()) {
                UIComponent found = Components.find(context, from, id);
                result.add(found == null ? id : found.getClientId(context));
            }
        }
        return String.join(" ", result);
    }
}
