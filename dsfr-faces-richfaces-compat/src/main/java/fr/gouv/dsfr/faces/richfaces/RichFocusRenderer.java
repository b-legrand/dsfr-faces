package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.render.DsfrRendererBase;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIForm;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * {@code <span id="form-focus" hidden data-rich-focus="form" data-invalid="form-name" data-preserve="false"
 * data-validation-aware="true"></span>}: richfaces.js applies the focus when the element appears (page load,
 * ajax update). {@code data-invalid}: client ids of the invalid inputs of the form, in page order (the
 * element with that id, or the first field inside it, e.g. the group of a {@code dsfr:inputText}).
 */
@FacesRenderer(componentFamily = RichFocus.FAMILY, rendererType = RichFocus.RENDERER_TYPE)
public class RichFocusRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String scope = "";
        UIComponent root = context.getViewRoot();
        for (UIComponent c = component.getParent(); c != null; c = c.getParent()) {
            if (c instanceof UIForm) {
                scope = c.getClientId(context);
                root = c;
                break;
            }
        }
        // invalid inputs, in page order: an ajax response does not always re-render them (aria-invalid)
        List<String> invalid = new ArrayList<>();
        root.visitTree(VisitContext.createVisitContext(context, null, Set.of(VisitHint.SKIP_UNRENDERED)),
                (visit, target) -> {
                    if (target instanceof UIInput input && !input.isValid()) {
                        invalid.add(input.getClientId(context));
                    }
                    return VisitResult.ACCEPT;
                });
        Object validationAware = component.getAttributes().get("validationAware");
        ResponseWriter w = context.getResponseWriter();
        w.startElement("span", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("hidden", "hidden", null);
        w.writeAttribute("data-rich-focus", scope, null);
        w.writeAttribute("data-invalid", String.join(" ", invalid), null);
        w.writeAttribute("data-preserve", String.valueOf(bool(component, "preserve")), null);
        w.writeAttribute("data-validation-aware",
                String.valueOf(validationAware == null || bool(component, "validationAware")), null);
        w.endElement("span");
    }
}
