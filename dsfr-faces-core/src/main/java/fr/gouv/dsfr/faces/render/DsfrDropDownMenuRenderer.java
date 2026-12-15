package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrDropDownMenu;
import fr.gouv.dsfr.faces.component.DsfrMenuGroup;
import fr.gouv.dsfr.faces.component.DsfrMenuSeparator;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * DSFR dropdown menu (beta: design only, markup and styles from dsfr-faces):
 * <pre>{@code
 * <div id="form-file" class="dsfr-faces-dropdown">
 *   <button type="button" id="form-file-button" class="fr-btn fr-btn--tertiary-no-outline fr-btn--sm
 *           dsfr-faces-dropdown__btn fr-icon-file-line fr-btn--icon-left" aria-expanded="false"
 *           aria-controls="form-file-menu">Fichier</button>
 *   <div class="fr-collapse dsfr-faces-dropdown__menu" id="form-file-menu">
 *     <ul class="dsfr-faces-dropdown__list">
 *       <li><a class="fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item" …>Nouveau</a></li>
 *       <li class="dsfr-faces-dropdown__group"><span class="dsfr-faces-dropdown__group-label">Enregistrer sous…</span>
 *         <ul class="dsfr-faces-dropdown__list">…</ul></li>
 *       <li class="dsfr-faces-dropdown__separator" aria-hidden="true"></li>
 *     </ul>
 *   </div>
 * </div>
 * }</pre>
 * Opened and closed by the DSFR collapse (disclosure button); dsfr-faces.js closes it on Escape and on a click
 * outside. The chevron of the trigger and the panel come from dsfr-faces.css.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrDropDownMenu.RENDERER_TYPE)
public class DsfrDropDownMenuRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        String menuId = id + "-menu";
        String icon = str(component, "icon");
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("dsfr-faces-dropdown", str(component, "styleClass")), null);

        w.startElement("button", null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("id", id + "-button", null);
        w.writeAttribute("class", classes("fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__btn",
                isBlank(icon) ? null : icon + " fr-btn--icon-left"), null);
        w.writeAttribute("aria-expanded", "false", null);
        w.writeAttribute("aria-controls", menuId, null);
        if (bool(component, "disabled")) {
            w.writeAttribute("disabled", "disabled", null);
        }
        facetOrText(context, component, "label", str(component, "label"));
        w.endElement("button");

        w.startElement("div", null);
        w.writeAttribute("class", "fr-collapse dsfr-faces-dropdown__menu", null);
        w.writeAttribute("id", menuId, null);
        writeList(context, w, component);
        w.endElement("div");
        w.endElement("div");
    }

    /** List of the items, groups and separators of a menu (also used by dsfr:contextMenu). */
    static void writeList(FacesContext context, ResponseWriter w, UIComponent parent) throws IOException {
        w.startElement("ul", null);
        w.writeAttribute("class", "dsfr-faces-dropdown__list", null);
        for (UIComponent child : parent.getChildren()) {
            if (!child.isRendered()) {
                continue;
            }
            if (child instanceof DsfrMenuSeparator) {
                w.startElement("li", null);
                w.writeAttribute("class", "dsfr-faces-dropdown__separator", null);
                w.writeAttribute("aria-hidden", "true", null);
                w.endElement("li");
            } else if (child instanceof DsfrMenuGroup) {
                w.startElement("li", null);
                w.writeAttribute("class", "dsfr-faces-dropdown__group", null);
                w.startElement("span", null);
                w.writeAttribute("class", "dsfr-faces-dropdown__group-label", null);
                facetOrText(context, child, "label", str(child, "label"));
                w.endElement("span");
                writeList(context, w, child);
                w.endElement("li");
            } else {
                w.startElement("li", null);
                child.encodeAll(context);
                w.endElement("li");
            }
        }
        w.endElement("ul");
    }
}
