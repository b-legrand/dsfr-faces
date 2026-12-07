package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrInputNumberSpinner;
import fr.gouv.dsfr.faces.component.DsfrInputText;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/** {@code dsfr:inputText} markup with {@code type="number" min max step}. */
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrInputNumberSpinner.RENDERER_TYPE)
public class DsfrInputNumberSpinnerRenderer extends DsfrInputTextRenderer {

    @Override
    protected void writeInputAttributes(FacesContext context, DsfrInputText input) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.writeAttribute("min", DsfrInputNumberSliderRenderer.number(input, "minValue", "0"), null);
        w.writeAttribute("max", DsfrInputNumberSliderRenderer.number(input, "maxValue", "100"), null);
        w.writeAttribute("step", DsfrInputNumberSliderRenderer.number(input, "step", "1"), null);
    }
}
