package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrOrderingList;
import fr.gouv.dsfr.faces.util.SelectItems;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.model.SelectItem;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One list, reordered (see {@link DsfrListShuttleRendererBase}). */
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrOrderingList.RENDERER_TYPE)
public class DsfrOrderingListRenderer extends DsfrListShuttleRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIInput input = (UIInput) component;
        String id = input.getClientId(context);
        List<FacesMessage> messages = context.getMessageList(id);
        boolean invalid = "error".equals(groupState(input, messages));

        Map<String, String> labels = items(context, input);
        List<String> order = currentValues(context, input);
        if (order.isEmpty() && input.getSubmittedValue() == null) {
            order.addAll(labels.keySet());
        }
        List<Option> options = new ArrayList<>();
        for (String value : order) {
            options.add(new Option(value, labels.getOrDefault(value, value)));
        }

        ResponseWriter w = context.getResponseWriter();
        startGroup(w, input, id, "dsfr-faces-pick-list dsfr-faces-ordering-list", messages);
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-pick-list__body", null);
        String caption = str(input, "caption");
        writeList(w, input, id, "target", isBlank(caption) ? "Éléments" : caption, options, invalid);
        writeActions(w, input, "Ordonner les éléments", ORDER_ACTIONS);
        w.endElement("div");
        endGroup(context, w, input, id, order, messages);
    }

    /**
     * Submitted string to text: {@code f:selectItems} if any, else the items of the value ({@code itemValue}
     * and {@code itemLabel} evaluated with {@code var}, else the columns, else the item).
     */
    private static Map<String, String> items(FacesContext context, UIInput input) {
        Map<String, String> labels = new LinkedHashMap<>();
        List<SelectItem> selectItems = SelectItems.collect(context, input);
        if (!selectItems.isEmpty()) {
            for (SelectItem item : selectItems) {
                String text = columnsText(context, input, item.getValue());
                labels.put(DsfrFieldRendererBase.itemString(context, input, item.getValue()),
                        text != null ? text : item.getLabel());
            }
            return labels;
        }
        String var = str(input, "var");
        Map<String, Object> requestMap = context.getExternalContext().getRequestMap();
        for (Object item : elements(input.getValue())) {
            Object value = item;
            String label = null;
            if (!isBlank(var)) {
                Object previous = requestMap.put(var, item);
                try {
                    Object itemValue = input.getAttributes().get("itemValue");
                    value = itemValue != null ? itemValue : item;
                    Object itemLabel = input.getAttributes().get("itemLabel");
                    label = itemLabel != null ? itemLabel.toString() : null;
                } finally {
                    if (previous == null) {
                        requestMap.remove(var);
                    } else {
                        requestMap.put(var, previous);
                    }
                }
            }
            if (label == null) {
                label = columnsText(context, input, item);
            }
            String string = DsfrFieldRendererBase.itemString(context, input, value);
            labels.put(string, label != null ? label : string);
        }
        return labels;
    }

    @Override
    public Object getConvertedValue(FacesContext context, UIComponent component, Object submittedValue)
            throws ConverterException {
        UIInput input = (UIInput) component;
        Class<?> itemType = null;
        for (Object item : elements(input.getValue())) {
            if (item != null) {
                itemType = item.getClass();
                break;
            }
        }
        return DsfrSelectManyCheckboxRenderer.convertValues(context, input, (String[]) submittedValue, itemType);
    }
}
