package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrHotKey;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code <span id="form-hk" hidden data-dsfr-faces-hotkey="right" data-selector="#form-pickList"
 * data-onkeydown="…"></span>}: dsfr-faces.js listens to the keyboard on the document.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrHotKey.RENDERER_TYPE)
public class DsfrHotKeyRenderer extends DsfrRendererBase {

    private static final Pattern ID_SELECTOR = Pattern.compile("#([A-Za-z_][\\w-]*)");

    @Override
    public void decode(FacesContext context, UIComponent component) {
        decodeBehaviors(context, component);
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        if (bool(component, "disabled")) {
            return;
        }
        String id = component.getClientId(context);
        ResponseWriter w = context.getResponseWriter();
        w.startElement("span", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("hidden", "hidden", null);
        String key = str(component, "key");
        w.writeAttribute("data-dsfr-faces-hotkey", key == null ? "" : key, null);
        attr(w, "data-selector", selector(context, component, str(component, "selector")));
        if (bool(component, "enabledInInput")) {
            w.writeAttribute("data-enabled-in-input", "true", null);
        }
        Object prevent = component.getAttributes().get("preventDefault");
        if (prevent != null && "false".equals(prevent.toString())) {
            w.writeAttribute("data-prevent-default", "false", null);
        }
        for (String event : new String[] {"keydown", "keyup"}) {
            attr(w, "data-on" + event, join(str(component, "on" + event), behaviorScript(context, component, event, id)));
        }
        w.endElement("span");
    }

    /** {@code #id} parts naming a component (and not an element id of the page) become its client id. */
    private static String selector(FacesContext context, UIComponent from, String selector) {
        if (isBlank(selector)) {
            return null;
        }
        Matcher m = ID_SELECTOR.matcher(selector);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            UIComponent found = Components.find(context, from, m.group(1));
            String id = found == null ? m.group(1) : found.getClientId(context).replace(":", "\\:");
            m.appendReplacement(sb, Matcher.quoteReplacement("#" + id));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String join(String user, String behaviors) {
        if (isBlank(user)) {
            return behaviors;
        }
        return isBlank(behaviors) ? user : user + "\n;" + behaviors;
    }
}
