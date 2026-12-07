package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrInputNumberSlider;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Renders, for clientId {@code form-volume}:
 * <pre>{@code
 * <div class="fr-range-group" id="form-volume">
 *   <label class="fr-label" for="form-volume-input">Volume<span class="fr-hint-text">…</span></label>
 *   <div class="fr-range">
 *     <span class="fr-range__output" aria-hidden="true">50</span>
 *     <input type="range" id="form-volume-input" name="form-volume" min="0" max="100" step="1" value="50"
 *            aria-describedby="form-volume-messages">
 *     <span class="fr-range__min" aria-hidden="true">0</span>
 *     <span class="fr-range__max" aria-hidden="true">100</span>
 *   </div>
 *   <div class="fr-messages-group" id="form-volume-messages" aria-live="polite"></div>
 * </div>
 * }</pre>
 * The output, min and max are updated by the DSFR JavaScript.
 */
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrInputNumberSlider.RENDERER_TYPE)
public class DsfrInputNumberSliderRenderer extends DsfrInputRendererBase {

    private static final Map<String, String> DOM_EVENTS = Map.of("valueChange", "change");

    @Override
    protected boolean isNotSubmittable(UIInput input) {
        return bool(input, "disabled") || bool(input, "readonly");
    }

    static String number(UIComponent component, String name, String defaultValue) {
        String value = str(component, name);
        return isBlank(value) ? defaultValue : value.trim();
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIInput input = (UIInput) component;
        String id = input.getClientId(context);
        String inputId = id + "-input";
        String messagesId = id + "-messages";
        List<FacesMessage> messages = context.getMessageList(id);
        String state = groupState(input, messages);
        boolean disabled = bool(input, "disabled");
        String min = number(input, "minValue", "0");
        String max = number(input, "maxValue", "100");
        String value = currentValue(context, input);

        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", null);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-range-group",
                state == null ? null : "fr-range-group--" + state,
                disabled ? "fr-range-group--disabled" : null), null);
        String label = str(input, "label");
        if (!isBlank(label)) {
            writeLabel(w, inputId, label, str(input, "hint"), input.isRequired());
        }

        w.startElement("div", null);
        w.writeAttribute("class", classes("fr-range", "sm".equals(str(input, "size")) ? "fr-range--sm" : null,
                str(input, "styleClass")), null);
        w.startElement("span", null);
        w.writeAttribute("class", "fr-range__output", null);
        w.writeAttribute("aria-hidden", "true", null);
        w.writeText(isBlank(value) ? min : value, null);
        w.endElement("span");

        w.startElement("input", input); // receives pass-through attributes
        w.writeAttribute("id", inputId, null);
        w.writeAttribute("name", id, null);
        w.writeAttribute("type", "range", null);
        w.writeAttribute("min", min, null);
        w.writeAttribute("max", max, null);
        w.writeAttribute("step", number(input, "step", "1"), null);
        w.writeAttribute("value", value, "value");
        w.writeAttribute("aria-describedby", messagesId, null);
        if (isBlank(label)) {
            attr(w, "aria-label", str(input, "title"));
        }
        if ("error".equals(state)) {
            w.writeAttribute("aria-invalid", "true", null);
        }
        if (disabled) {
            w.writeAttribute("disabled", "disabled", null);
        }
        renderBehaviors(context, input, id, DOM_EVENTS, false);
        w.endElement("input");

        boolean boundaries = !"false".equals(str(input, "showBoundaryValues"));
        if (boundaries) {
            boundary(w, "fr-range__min", min);
            boundary(w, "fr-range__max", max);
        }
        w.endElement("div");

        writeMessagesGroup(w, null, messagesId, null, messages);
        w.endElement("div");
    }

    private static void boundary(ResponseWriter w, String cssClass, String value) throws IOException {
        w.startElement("span", null);
        w.writeAttribute("class", cssClass, null);
        w.writeAttribute("aria-hidden", "true", null);
        w.writeText(value, null);
        w.endElement("span");
    }
}
