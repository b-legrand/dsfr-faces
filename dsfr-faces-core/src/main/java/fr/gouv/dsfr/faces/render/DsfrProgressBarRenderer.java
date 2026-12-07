package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrProgressBar;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * <pre>{@code
 * <div id="form-pb" class="dsfr-faces-progress-bar" data-dsfr-faces-progress-bar="ajax" data-value="40"
 *      data-min="0" data-max="100" data-interval="1000" data-enabled="true">
 *   <div class="dsfr-faces-progress-bar__initial" hidden>initial facet</div>
 *   <div class="dsfr-faces-progress-bar__progress">
 *     <progress id="form-pb-progress" max="100" value="40" aria-labelledby="form-pb-label">40 %</progress>
 *     <div class="dsfr-faces-progress-bar__label fr-hint-text" id="form-pb-label">children or label</div>
 *   </div>
 *   <div class="dsfr-faces-progress-bar__finish" hidden>finish facet</div>
 * </div>
 * }</pre>
 * Every part is rendered, the current one visible: in client mode dsfr-faces.js switches them.
 * The ajax polling (dsfr-faces.js) sends {@code execute=render=clientId} and the behavior event {@code begin}.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrProgressBar.RENDERER_TYPE)
public class DsfrProgressBarRenderer extends DsfrRendererBase {

    @Override
    public void decode(FacesContext context, UIComponent component) {
        decodeBehaviors(context, component);
    }

    private static BigDecimal number(UIComponent component, String name, BigDecimal defaultValue) {
        Object value = component.getAttributes().get(name);
        if (value == null || value.toString().isBlank()) {
            return defaultValue;
        }
        try {
            return new BigDecimal(value.toString().trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        BigDecimal min = number(component, "minValue", BigDecimal.ZERO);
        BigDecimal max = number(component, "maxValue", BigDecimal.valueOf(100));
        BigDecimal value = number(component, "value", min.subtract(BigDecimal.ONE));
        String state = value.compareTo(min) < 0 ? "initial" : value.compareTo(max) >= 0 ? "finish" : "progress";
        UIComponent initial = component.getFacet("initial");
        UIComponent finish = component.getFacet("finish") != null ? component.getFacet("finish")
                : component.getFacet("complete");
        // without facet for the state, the bar is shown (empty or full)
        String shown = "initial".equals(state) && initial == null || "finish".equals(state) && finish == null
                ? "progress" : state;
        Object enabled = component.getAttributes().get("enabled");

        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("dsfr-faces-progress-bar", str(component, "styleClass")), null);
        w.writeAttribute("data-dsfr-faces-progress-bar", "client".equals(str(component, "mode")) ? "client" : "ajax", null);
        w.writeAttribute("data-value", value.toPlainString(), null);
        w.writeAttribute("data-min", min.toPlainString(), null);
        w.writeAttribute("data-max", max.toPlainString(), null);
        w.writeAttribute("data-interval", number(component, "interval", BigDecimal.valueOf(1000)).toPlainString(), null);
        w.writeAttribute("data-enabled", String.valueOf(enabled == null || Boolean.TRUE.equals(enabled)
                || "true".equals(enabled)), null);
        String label = str(component, "label");
        attr(w, "data-label", label);

        part(context, w, "initial", initial, shown);

        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-progress-bar__progress", null);
        if (!"progress".equals(shown)) {
            w.writeAttribute("hidden", "hidden", null);
        }
        BigDecimal range = max.subtract(min);
        BigDecimal position = value.max(min).min(max).subtract(min);
        w.startElement("progress", null);
        w.writeAttribute("id", id + "-progress", null);
        w.writeAttribute("max", range.toPlainString(), null);
        w.writeAttribute("value", position.toPlainString(), null);
        w.writeAttribute("aria-labelledby", id + "-label", null);
        w.writeText(position.toPlainString() + " / " + range.toPlainString(), null);
        w.endElement("progress");
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-progress-bar__label fr-hint-text", null);
        w.writeAttribute("id", id + "-label", null);
        boolean children = false;
        for (UIComponent child : component.getChildren()) {
            if (child.isRendered()) {
                child.encodeAll(context);
                children = true;
            }
        }
        if (!children) {
            w.writeText(isBlank(label) ? "Progression" : label.replace("{value}", value.toPlainString())
                    .replace("{minValue}", min.toPlainString()).replace("{maxValue}", max.toPlainString()), null);
        }
        w.endElement("div");
        w.endElement("div");

        part(context, w, "finish", finish, shown);
        w.endElement("div");
    }

    private static void part(FacesContext context, ResponseWriter w, String name, UIComponent facet, String shown)
            throws IOException {
        if (facet == null) {
            return;
        }
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-progress-bar__" + name, null);
        if (!name.equals(shown)) {
            w.writeAttribute("hidden", "hidden", null);
        }
        if (facet.isRendered()) {
            facet.encodeAll(context);
        }
        w.endElement("div");
    }
}
