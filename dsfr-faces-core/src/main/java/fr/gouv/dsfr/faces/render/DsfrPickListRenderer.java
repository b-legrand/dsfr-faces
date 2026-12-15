package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrPickList;
import fr.gouv.dsfr.faces.util.SelectItems;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.UISelectMany;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.convert.ConverterException;
import jakarta.faces.model.SelectItem;
import jakarta.faces.model.SelectItemGroup;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Two lists, available and chosen items (see {@link DsfrListShuttleRendererBase}). */
@FacesRenderer(componentFamily = UISelectMany.COMPONENT_FAMILY, rendererType = DsfrPickList.RENDERER_TYPE)
public class DsfrPickListRenderer extends DsfrListShuttleRendererBase {

    private static final String[][] MOVE_ACTIONS = {
            {"add", "addText", "Ajouter"}, {"addAll", "addAllText", "Tout ajouter"},
            {"remove", "removeText", "Retirer"}, {"removeAll", "removeAllText", "Tout retirer"}};

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        UIInput input = (UIInput) component;
        String id = input.getClientId(context);
        List<FacesMessage> messages = context.getMessageList(id);
        boolean invalid = "error".equals(groupState(input, messages));

        Map<String, String> labels = new LinkedHashMap<>();
        for (SelectItem item : flatten(SelectItems.collect(context, input))) {
            String text = columnsText(context, input, item.getValue());
            labels.put(DsfrFieldRendererBase.itemString(context, input, item.getValue()),
                    text != null ? text : item.getLabel());
        }
        List<String> chosen = currentValues(context, input);
        List<Option> source = new ArrayList<>();
        labels.forEach((value, label) -> {
            if (!chosen.contains(value)) {
                source.add(new Option(value, label));
            }
        });
        List<Option> target = new ArrayList<>();
        for (String value : chosen) {
            target.add(new Option(value, labels.getOrDefault(value, value)));
        }

        ResponseWriter w = context.getResponseWriter();
        startGroup(w, input, id, "dsfr-faces-pick-list", messages);
        w.startElement("div", null);
        w.writeAttribute("class", "dsfr-faces-pick-list__body", null);
        String sourceCaption = str(input, "sourceCaption");
        writeList(w, input, id, "source", isBlank(sourceCaption) ? "Éléments disponibles" : sourceCaption, source,
                invalid);
        writeActions(w, input, "Déplacer les éléments", MOVE_ACTIONS);
        String targetCaption = str(input, "targetCaption");
        writeList(w, input, id, "target", isBlank(targetCaption) ? "Éléments choisis" : targetCaption, target,
                invalid);
        if (bool(input, "orderable")) {
            writeActions(w, input, "Ordonner les éléments choisis", ORDER_ACTIONS);
        }
        w.endElement("div");
        endGroup(context, w, input, id, chosen, messages);
    }

    @Override
    public Object getConvertedValue(FacesContext context, UIComponent component, Object submittedValue)
            throws ConverterException {
        UIInput input = (UIInput) component;
        Class<?> itemType = null;
        for (SelectItem item : flatten(SelectItems.collect(context, input))) {
            if (item.getValue() != null) {
                itemType = item.getValue().getClass();
                break;
            }
        }
        return DsfrSelectManyCheckboxRenderer.convertValues(context, input, (String[]) submittedValue, itemType);
    }

    private static List<SelectItem> flatten(List<SelectItem> items) {
        List<SelectItem> result = new ArrayList<>();
        for (SelectItem item : items) {
            if (item instanceof SelectItemGroup group) {
                result.addAll(flatten(List.of(group.getSelectItems())));
            } else {
                result.add(item);
            }
        }
        return result;
    }
}
