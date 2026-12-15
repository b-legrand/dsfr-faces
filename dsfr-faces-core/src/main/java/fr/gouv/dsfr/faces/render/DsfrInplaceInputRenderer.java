package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrInplaceInput;
import fr.gouv.dsfr.faces.component.DsfrInputText;
import jakarta.faces.component.UIInput;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * DSFR text field (see {@link DsfrInputTextRenderer}); without {@code label}, {@code aria-label} is the
 * {@code defaultLabel} (the label of the group is then empty).
 */
@FacesRenderer(componentFamily = UIInput.COMPONENT_FAMILY, rendererType = DsfrInplaceInput.RENDERER_TYPE)
public class DsfrInplaceInputRenderer extends DsfrInputTextRenderer {

    @Override
    protected void writeInputAttributes(FacesContext context, DsfrInputText input) throws IOException {
        if (isBlank(input.getLabel())) {
            attr(context.getResponseWriter(), "aria-label", str(input, "defaultLabel"));
        }
    }
}
