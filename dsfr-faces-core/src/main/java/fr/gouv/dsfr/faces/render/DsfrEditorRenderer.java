package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrEditor;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * {@code <textarea class="fr-input dsfr-faces-editor" rows="10">} (see {@link DsfrInputTextareaRenderer}):
 * degraded rendering of {@code rich:editor}, the HTML value is edited as text.
 */
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrEditor.RENDERER_TYPE)
public class DsfrEditorRenderer extends DsfrInputTextareaRenderer {

    @Override
    protected void encodeControl(FacesContext context, UIInput input, String controlId, String messagesId,
                                 String state) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("textarea", input);
        writeControlAttributes(context, input, controlId, messagesId, state, "fr-input dsfr-faces-editor");
        String rows = str(input, "rows");
        w.writeAttribute("rows", isBlank(rows) ? "10" : rows, null);
        attr(w, "placeholder", str(input, "placeholder"));
        attr(w, "maxlength", str(input, "maxlength"));
        w.writeText(currentValue(context, input), "value");
        w.endElement("textarea");
    }
}
