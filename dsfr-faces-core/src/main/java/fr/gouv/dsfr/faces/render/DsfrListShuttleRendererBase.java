package fr.gouv.dsfr.faces.render;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIColumn;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import java.io.IOException;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lists of {@code dsfr:pickList} and {@code dsfr:orderingList}: native {@code select multiple} (fr-select)
 * moved and reordered by dsfr-faces.js, the value being submitted as hidden fields named after the client id,
 * in order:
 * <pre>{@code
 * <div id="form-pl" class="dsfr-faces-pick-list" data-dsfr-faces-pick-list role="group" aria-labelledby="form-pl-label">
 *   <p class="fr-label" id="form-pl-label">Villes</p>
 *   <div class="dsfr-faces-pick-list__body">
 *     <div class="fr-select-group dsfr-faces-pick-list__list"><label class="fr-label" for="form-pl-source">…</label>
 *       <select class="fr-select" id="form-pl-source" multiple size="8" data-list="source">…</select></div>
 *     <div class="dsfr-faces-pick-list__actions"><button type="button" class="fr-btn fr-btn--secondary fr-btn--sm"
 *       data-dsfr-faces-list-action="add">Ajouter</button>…</div>
 *     <div class="fr-select-group dsfr-faces-pick-list__list">… data-list="target" …</div>
 *   </div>
 *   <input type="hidden" name="form-pl-submitted" value="1" onchange="…ajax…">
 *   <div class="dsfr-faces-pick-list__values" hidden><input type="hidden" name="form-pl" value="…">…</div>
 *   <div class="fr-messages-group" id="form-pl-messages" aria-live="polite"></div>
 * </div>
 * }</pre>
 * The marker field tells "nothing chosen" from "not submitted"; it carries the client behaviors, dsfr-faces.js
 * firing {@code change} on it after each move (the ajax source is the client id of the group).
 */
public abstract class DsfrListShuttleRendererBase extends DsfrInputRendererBase {

    /** An item: submitted string and text. */
    protected record Option(String value, String label) {
    }

    private static final Pattern TAG = Pattern.compile("<[^>]*>");
    private static final Pattern ENTITY = Pattern.compile("&(#x[0-9a-fA-F]+|#[0-9]+|amp|lt|gt|quot|apos|nbsp);");

    @Override
    protected boolean isNotSubmittable(UIInput input) {
        return bool(input, "disabled");
    }

    @Override
    public void decode(FacesContext context, UIComponent component) {
        UIInput input = (UIInput) component;
        if (isNotSubmittable(input)) {
            return;
        }
        decodeBehaviors(context, component);
        String id = component.getClientId(context);
        if (!context.getExternalContext().getRequestParameterMap().containsKey(id + "-submitted")) {
            return;
        }
        String[] values = context.getExternalContext().getRequestParameterValuesMap().get(id);
        input.setSubmittedValue(values == null ? new String[0] : values);
    }

    /** Strings of the current value, in order: submitted after a failed validation, else from the value. */
    protected static List<String> currentValues(FacesContext context, UIInput input) {
        List<String> result = new ArrayList<>();
        if (input.getSubmittedValue() instanceof String[] submitted) {
            result.addAll(List.of(submitted));
            return result;
        }
        for (Object value : elements(input.getValue())) {
            result.add(DsfrFieldRendererBase.itemString(context, input, value));
        }
        return result;
    }

    /** Elements of an array or a collection (empty for null or another value). */
    protected static List<Object> elements(Object value) {
        List<Object> result = new ArrayList<>();
        if (value instanceof Collection<?> collection) {
            result.addAll(collection);
        } else if (value != null && value.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(value); i++) {
                result.add(Array.get(value, i));
            }
        }
        return result;
    }

    /**
     * Text of an item shown with {@code var} and {@code rich:column} children: the text rendered by each
     * column (tags removed), joined by " – "; {@code null} without columns.
     */
    protected static String columnsText(FacesContext context, UIComponent component, Object item) {
        List<UIColumn> columns = new ArrayList<>();
        for (UIComponent child : component.getChildren()) {
            if (child instanceof UIColumn column && column.isRendered()) {
                columns.add(column);
            }
        }
        String var = str(component, "var");
        if (columns.isEmpty() || isBlank(var)) {
            return null;
        }
        Map<String, Object> requestMap = context.getExternalContext().getRequestMap();
        Object previous = requestMap.put(var, item);
        ResponseWriter original = context.getResponseWriter();
        List<String> parts = new ArrayList<>();
        try {
            for (UIColumn column : columns) {
                StringWriter out = new StringWriter();
                context.setResponseWriter(original.cloneWithWriter(out));
                for (UIComponent content : column.getChildren()) {
                    content.encodeAll(context);
                }
                String text = unescape(TAG.matcher(out.toString()).replaceAll(" ")).replaceAll("\\s+", " ").trim();
                if (!text.isEmpty()) {
                    parts.add(text);
                }
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        } finally {
            context.setResponseWriter(original);
            if (previous == null) {
                requestMap.remove(var);
            } else {
                requestMap.put(var, previous);
            }
        }
        return String.join(" – ", parts);
    }

    private static String unescape(String html) {
        Matcher m = ENTITY.matcher(html);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String e = m.group(1);
            String r = switch (e) {
                case "amp" -> "&";
                case "lt" -> "<";
                case "gt" -> ">";
                case "quot" -> "\"";
                case "apos" -> "'";
                case "nbsp" -> " ";
                default -> new String(Character.toChars(e.startsWith("#x")
                        ? Integer.parseInt(e.substring(2), 16) : Integer.parseInt(e.substring(1))));
            };
            m.appendReplacement(sb, Matcher.quoteReplacement(r));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // ------------------------------------------------------------------ markup

    /** Start of the group: wrapper (client id), optional title (label, hint). */
    protected static void startGroup(ResponseWriter w, UIInput input, String id, String cssClass,
                                     List<FacesMessage> messages) throws IOException {
        String state = groupState(input, messages);
        w.startElement("div", input);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes(cssClass, "error".equals(state) ? cssClass + "--error" : null,
                str(input, "styleClass")), null);
        w.writeAttribute("data-dsfr-faces-pick-list", "", null);
        if (bool(input, "disabled")) {
            w.writeAttribute("data-disabled", "true", null);
        }
        w.writeAttribute("role", "group", null);
        String label = str(input, "label");
        if (!isBlank(label)) {
            w.writeAttribute("aria-labelledby", id + "-label", null);
            w.startElement("p", null);
            w.writeAttribute("class", "fr-label", null);
            w.writeAttribute("id", id + "-label", null);
            w.writeText(label + (input.isRequired() ? " *" : ""), null);
            String hint = str(input, "hint");
            if (!isBlank(hint)) {
                w.startElement("span", null);
                w.writeAttribute("class", "fr-hint-text", null);
                w.writeText(hint, null);
                w.endElement("span");
            }
            w.endElement("p");
        }
    }

    /** A list with its label: {@code div.fr-select-group > label + select[multiple]}. */
    protected static void writeList(ResponseWriter w, UIInput input, String id, String list, String caption,
                                    List<Option> options, boolean invalid) throws IOException {
        w.startElement("div", null);
        w.writeAttribute("class", classes("fr-select-group dsfr-faces-pick-list__list",
                invalid ? "fr-select-group--error" : null), null);
        w.startElement("label", null);
        w.writeAttribute("class", "fr-label", null);
        w.writeAttribute("for", id + "-" + list, null);
        w.writeText(caption, null);
        w.endElement("label");
        w.startElement("select", null);
        w.writeAttribute("class", "fr-select", null);
        w.writeAttribute("id", id + "-" + list, null);
        w.writeAttribute("multiple", "multiple", null);
        String size = str(input, "size");
        w.writeAttribute("size", isBlank(size) ? "8" : size, null);
        w.writeAttribute("data-list", list, null);
        w.writeAttribute("aria-describedby", id + "-messages", null);
        if (invalid) {
            w.writeAttribute("aria-invalid", "true", null);
        }
        if (bool(input, "disabled")) {
            w.writeAttribute("disabled", "disabled", null);
        }
        for (Option option : options) {
            w.startElement("option", null);
            w.writeAttribute("value", option.value(), null);
            w.writeText(option.label(), null);
            w.endElement("option");
        }
        w.endElement("select");
        w.endElement("div");
    }

    /** Buttons moving the items; actions: add, addAll, remove, removeAll, top, up, down, bottom. */
    protected static void writeActions(ResponseWriter w, UIInput input, String label, String[][] actions)
            throws IOException {
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-pick-list__actions", null);
        w.writeAttribute("role", "group", null);
        w.writeAttribute("aria-label", label, null);
        for (String[] action : actions) {
            String text = str(input, action[1]);
            w.startElement("button", null);
            w.writeAttribute("type", "button", null);
            w.writeAttribute("class", "fr-btn fr-btn--secondary fr-btn--sm", null);
            w.writeAttribute("data-dsfr-faces-list-action", action[0], null);
            if (bool(input, "disabled")) {
                w.writeAttribute("disabled", "disabled", null);
            }
            w.writeText(isBlank(text) ? action[2] : text, null);
            w.endElement("button");
        }
        w.endElement("div");
    }

    /** Marker field (with the client behaviors), values in order, messages; end of the group. */
    protected static void endGroup(FacesContext context, ResponseWriter w, UIInput input, String id,
                                   List<String> values, List<FacesMessage> messages) throws IOException {
        w.startElement("input", null);
        w.writeAttribute("type", "hidden", null);
        w.writeAttribute("name", id + "-submitted", null);
        w.writeAttribute("value", "1", null);
        w.writeAttribute("data-dsfr-faces-list-marker", "", null);
        renderBehaviors(context, input, id, DsfrFieldRendererBase.DOM_EVENTS, false);
        w.endElement("input");
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-pick-list__values", null);
        w.writeAttribute("data-name", id, null);
        w.writeAttribute("hidden", "hidden", null);
        for (String value : values) {
            w.startElement("input", null);
            w.writeAttribute("type", "hidden", null);
            w.writeAttribute("name", id, null);
            w.writeAttribute("value", value, null);
            w.endElement("input");
        }
        w.endElement("div");
        writeMessagesGroup(w, null, id + "-messages", null, messages);
        w.endElement("div");
    }

    protected static final String[][] ORDER_ACTIONS = {
            {"top", "upTopText", "Premier"}, {"up", "upText", "Monter"},
            {"down", "downText", "Descendre"}, {"bottom", "downBottomText", "Dernier"}};
}
