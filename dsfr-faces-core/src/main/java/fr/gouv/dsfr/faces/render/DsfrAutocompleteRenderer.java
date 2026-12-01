package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrAutocomplete;
import fr.gouv.dsfr.faces.component.DsfrInputText;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;

/**
 * {@code dsfr:inputText} markup, plus:
 * <pre>{@code
 * <input … list="form-city-list" autocomplete="off" data-dsfr-faces-autocomplete="form-city"
 *        data-mode="cachedAjax" data-min-chars="2">
 * <datalist id="form-city-list"><option value="Albi"></option>…</datalist>
 * }</pre>
 * In ajax modes, dsfr-faces.js sends the suggestion requests and {@code DsfrPartialViewContext} answers them
 * with an update of the datalist only ({@link #writeList}).
 */
@ResourceDependency(library = "jakarta.faces", name = "faces.js")
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrAutocomplete.RENDERER_TYPE)
public class DsfrAutocompleteRenderer extends DsfrInputTextRenderer {

    public static String listId(FacesContext context, UIComponent component) {
        return component.getClientId(context) + "-list";
    }

    /** True for a suggestion request of this field. */
    public static boolean isSuggestionRequest(FacesContext context, UIComponent component) {
        return component.getClientId(context).equals(
                context.getExternalContext().getRequestParameterMap().get(DsfrAutocomplete.REQUEST_PARAM));
    }

    @Override
    public void decode(FacesContext context, UIComponent component) {
        super.decode(context, component);
        if (isSuggestionRequest(context, component)) {
            context.renderResponse(); // no validation, no model update: only the list is rendered
        }
    }

    @Override
    protected void writeInputAttributes(FacesContext context, DsfrInputText input) throws IOException {
        DsfrAutocomplete auto = (DsfrAutocomplete) input;
        ResponseWriter w = context.getResponseWriter();
        w.writeAttribute("list", listId(context, auto), null);
        if (auto.getAutocomplete() == null) {
            w.writeAttribute("autocomplete", "off", null); // the browser history would hide the suggestions
        }
        w.writeAttribute("data-dsfr-faces-autocomplete", auto.getClientId(context), null);
        w.writeAttribute("data-mode", auto.getMode(), null);
        w.writeAttribute("data-min-chars", String.valueOf(auto.getMinChars()), null);
    }

    @Override
    protected void writeAfterInput(FacesContext context, DsfrInputText input) throws IOException {
        DsfrAutocomplete auto = (DsfrAutocomplete) input;
        writeList(context, auto, auto.isClientMode() ? auto.suggestions(context, "") : List.of());
    }

    /** {@code <datalist id="…-list"><option value="…"></option>…</datalist>} */
    public static void writeList(FacesContext context, DsfrAutocomplete auto, List<String> suggestions)
            throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("datalist", null);
        w.writeAttribute("id", listId(context, auto), null);
        for (String suggestion : suggestions) {
            w.startElement("option", null);
            w.writeAttribute("value", suggestion, null);
            w.endElement("option");
        }
        w.endElement("datalist");
    }
}
