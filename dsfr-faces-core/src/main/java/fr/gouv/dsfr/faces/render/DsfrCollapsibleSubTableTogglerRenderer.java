package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrCollapsibleSubTable;
import fr.gouv.dsfr.faces.component.DsfrCollapsibleSubTableToggler;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * {@code <button type="button" class="fr-btn fr-btn--tertiary-no-outline fr-btn--sm fr-icon-arrow-down-s-line
 * dsfr-faces-subtable-toggler" aria-expanded="true" aria-controls="form-t-0-sub-row-0 …" title="Détail">Détail</button>}
 * (DSFR icon-only button); dsfr-faces.js hides or shows the rows it controls.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrCollapsibleSubTableToggler.RENDERER_TYPE)
public class DsfrCollapsibleSubTableTogglerRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String target = str(component, "for");
        UIComponent found = isBlank(target) ? null : Components.find(context, component, target);
        if (!(found instanceof DsfrCollapsibleSubTable sub)) {
            return;
        }
        String label = str(component, "label");
        if (isBlank(label)) {
            label = "Détail";
        }
        ResponseWriter w = context.getResponseWriter();
        w.startElement("button", component);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("fr-btn fr-btn--tertiary-no-outline fr-btn--sm fr-icon-arrow-down-s-line",
                "dsfr-faces-subtable-toggler", str(component, "styleClass")), null);
        w.writeAttribute("aria-expanded", String.valueOf(sub.initiallyExpanded()), null);
        w.writeAttribute("aria-controls", String.join(" ", DsfrDataTableRenderer.subTableRowIds(context, sub)), null);
        w.writeAttribute("title", label, null);
        w.writeText(label, null);
        w.endElement("button");
    }
}
