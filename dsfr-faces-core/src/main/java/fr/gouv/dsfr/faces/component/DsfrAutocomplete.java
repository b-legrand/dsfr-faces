package fr.gouv.dsfr.faces.component;

import jakarta.el.MethodExpression;
import jakarta.el.ValueExpression;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * {@code <dsfr:autocomplete>}: DSFR text field with suggestions, shown by the browser from a native
 * {@code <datalist>}. Replaces {@code rich:autocomplete} in degraded mode (no custom layout: one text per
 * suggestion). The DSFR has no autocomplete component.
 * <ul>
 *     <li>{@code mode="client"}: every suggestion is rendered with the page ({@code autocompleteList}, or
 *     {@code autocompleteMethod} called with an empty prefix), the browser filters them;</li>
 *     <li>{@code cachedAjax} (default), {@code lazyClient}: once {@code minChars} characters are typed, an ajax
 *     request fetches the suggestions for that prefix (method called with it, or list filtered), the browser
 *     filters them further; {@code ajax}: a request for every change.</li>
 * </ul>
 * The suggestion requests decode the field only (no validation, no model update) and update the list only.
 * Suggestion text: {@code fetchValue} evaluated with {@code var}, otherwise the converter or
 * {@code toString()} of the item.
 */
@FacesComponent(DsfrAutocomplete.COMPONENT_TYPE)
public class DsfrAutocomplete extends DsfrInputText {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Autocomplete";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.AutocompleteRenderer";

    /** Request parameter of a suggestion request: the clientId of the field. */
    public static final String REQUEST_PARAM = "fr.gouv.dsfr.autocomplete";

    public DsfrAutocomplete() {
        setRendererType(RENDERER_TYPE);
    }

    public MethodExpression getAutocompleteMethod() {
        return (MethodExpression) getStateHelper().get("autocompleteMethod");
    }

    public void setAutocompleteMethod(MethodExpression method) {
        getStateHelper().put("autocompleteMethod", method);
    }

    /** client, lazyClient, ajax or cachedAjax (default). */
    public String getMode() {
        return (String) getStateHelper().eval("mode", "cachedAjax");
    }

    public void setMode(String mode) {
        getStateHelper().put("mode", mode);
    }

    public int getMinChars() {
        Object value = getStateHelper().eval("minChars", 1);
        return value instanceof Number n ? n.intValue() : Integer.parseInt(value.toString());
    }

    public void setMinChars(int minChars) {
        getStateHelper().put("minChars", minChars);
    }

    public boolean isClientMode() {
        return "client".equals(getMode());
    }

    /** Suggestion texts for a prefix ("" for every suggestion). */
    public List<String> suggestions(FacesContext context, String prefix) {
        Object source;
        MethodExpression method = getAutocompleteMethod();
        boolean filter = method == null;
        if (method != null) {
            source = method.invoke(context.getELContext(), new Object[] {prefix});
        } else {
            source = getAttributes().get("autocompleteList");
        }
        List<Object> items = new ArrayList<>();
        if (source instanceof Collection<?> collection) {
            items.addAll(collection);
        } else if (source instanceof Object[] array) {
            items.addAll(Arrays.asList(array));
        } else if (source != null) {
            items.add(source);
        }
        String var = (String) getAttributes().get("var");
        ValueExpression fetch = getValueExpression("fetchValue");
        Map<String, Object> request = context.getExternalContext().getRequestMap();
        Object previous = var == null ? null : request.get(var);
        String lowerPrefix = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        try {
            for (Object item : items) {
                String text;
                if (var != null) {
                    request.put(var, item);
                }
                if (fetch != null) {
                    Object value = fetch.getValue(context.getELContext());
                    text = value == null ? "" : value.toString();
                } else {
                    text = text(context, item);
                }
                if (!filter || text.toLowerCase(Locale.ROOT).startsWith(lowerPrefix)) {
                    result.add(text);
                }
            }
        } finally {
            if (var != null) {
                if (previous == null) {
                    request.remove(var);
                } else {
                    request.put(var, previous);
                }
            }
        }
        return result;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private String text(FacesContext context, Object item) {
        if (item == null) {
            return "";
        }
        Converter converter = getConverter();
        if (converter == null && !(item instanceof String)) {
            converter = context.getApplication().createConverter(item.getClass());
        }
        return converter == null ? item.toString() : converter.getAsString(context, this, item);
    }
}
