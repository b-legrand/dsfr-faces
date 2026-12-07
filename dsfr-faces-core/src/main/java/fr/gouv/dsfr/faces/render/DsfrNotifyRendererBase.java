package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrNotifyStack;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import java.io.IOException;

/**
 * Notifications ({@code dsfr:notify}, {@code dsfr:notifyMessages}): a hidden placeholder holding the alerts;
 * dsfr-faces.js copies them into the stack each time the placeholder is rendered (page load, ajax update),
 * then removes them after {@code stayTime}.
 * <pre>{@code
 * <div id="form-notify" class="dsfr-faces-notify" hidden data-dsfr-faces-notify data-stack="form-stack"
 *      data-stay-time="8000" data-sticky="false">
 *   <div class="fr-alert fr-alert--info fr-alert--sm"><p class="fr-alert__title">…</p><p>…</p>
 *     <button type="button" class="fr-btn--close fr-btn" title="Masquer le message">Masquer le message</button>
 *   </div>
 * </div>
 * }</pre>
 */
public abstract class DsfrNotifyRendererBase extends DsfrRendererBase {

    protected static void startPlaceholder(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", "dsfr-faces-notify", null);
        w.writeAttribute("hidden", "hidden", null);
        w.writeAttribute("data-dsfr-faces-notify", "", null);
        attr(w, "data-stack", stack(context, component));
        String stayTime = str(component, "stayTime");
        w.writeAttribute("data-stay-time", isBlank(stayTime) ? "8000" : stayTime.trim(), null);
        w.writeAttribute("data-sticky", String.valueOf(bool(component, "sticky")), null);
    }

    /** Client id of the stack: attribute {@code stack}, else the enclosing dsfr:notifyStack, else none. */
    private static String stack(FacesContext context, UIComponent component) {
        String id = str(component, "stack");
        if (!isBlank(id)) {
            UIComponent stack = Components.find(context, component, id);
            return stack == null ? null : stack.getClientId(context);
        }
        for (UIComponent parent = component.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof DsfrNotifyStack) {
                return parent.getClientId(context);
            }
        }
        return null;
    }

    /** One DSFR alert; {@code summary} and {@code detail} may be null. */
    protected static void writeAlert(ResponseWriter w, UIComponent component, String severity, String summary,
                                     String detail) throws IOException {
        if (isBlank(summary) && isBlank(detail)) {
            return;
        }
        boolean escape = !"false".equals(str(component, "escape"));
        boolean titled = !isBlank(summary) && !isBlank(detail);
        w.startElement("div", null);
        w.writeAttribute("class", classes("fr-alert", "fr-alert--" + severity, titled ? null : "fr-alert--sm",
                str(component, "styleClass")), null);
        if (titled) {
            w.startElement("p", null);
            w.writeAttribute("class", "fr-alert__title", null);
            text(w, summary, escape);
            w.endElement("p");
        }
        w.startElement("p", null);
        text(w, titled ? detail : isBlank(summary) ? detail : summary, escape);
        w.endElement("p");
        if (!"false".equals(str(component, "showCloseButton"))) {
            w.startElement("button", null);
            w.writeAttribute("type", "button", null);
            w.writeAttribute("class", "fr-btn--close fr-btn", null);
            w.writeAttribute("title", "Masquer le message", null);
            w.writeText("Masquer le message", null);
            w.endElement("button");
        }
        w.endElement("div");
    }

    private static void text(ResponseWriter w, String text, boolean escape) throws IOException {
        if (escape) {
            w.writeText(text, null);
        } else {
            w.write(text); // escape="false": HTML on purpose, as with RichFaces
        }
    }
}
