package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrPanelMenu;
import fr.gouv.dsfr.faces.component.DsfrPanelMenuGroup;
import fr.gouv.dsfr.faces.component.DsfrPanelMenuItem;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * <pre>{@code
 * <nav id="form-menu" class="fr-sidemenu" role="navigation" aria-label="Rubriques">
 *   <div class="fr-sidemenu__inner">
 *     <button type="button" class="fr-sidemenu__btn" aria-expanded="false" aria-controls="form-menu-collapse">Rubriques</button>
 *     <div class="fr-collapse" id="form-menu-collapse">
 *       <p class="fr-sidemenu__title">Rubriques</p>               (label only)
 *       <ul class="fr-sidemenu__list">
 *         <li class="fr-sidemenu__item fr-sidemenu__item--active">
 *           <button type="button" class="fr-sidemenu__btn" aria-expanded="true" aria-controls="form-g1-collapse">Groupe 1</button>
 *           <div class="fr-collapse" id="form-g1-collapse"><ul class="fr-sidemenu__list">…</ul></div>
 *         </li>
 *         <li class="fr-sidemenu__item"><a class="fr-sidemenu__link" href="#" …>Élément</a></li>
 *       </ul>
 *     </div>
 *   </div>
 * </nav>
 * }</pre>
 * The button before the list is shown by the DSFR on small screens only.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrPanelMenu.RENDERER_TYPE)
public class DsfrPanelMenuRenderer extends DsfrRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        String id = component.getClientId(context);
        String label = str(component, "label");
        String name = isBlank(label) ? "Menu" : label;
        ResponseWriter w = context.getResponseWriter();
        w.startElement("nav", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-sidemenu", str(component, "styleClass")), null);
        w.writeAttribute("role", "navigation", null);
        w.writeAttribute("aria-label", name, null);
        w.startElement("div", null);
        w.writeAttribute("class", "fr-sidemenu__inner", null);
        w.startElement("button", null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("class", "fr-sidemenu__btn", null);
        w.writeAttribute("aria-expanded", "false", null);
        w.writeAttribute("aria-controls", id + "-collapse", null);
        w.writeText(name, null);
        w.endElement("button");
        w.startElement("div", null);
        w.writeAttribute("class", "fr-collapse", null);
        w.writeAttribute("id", id + "-collapse", null);
        if (!isBlank(label)) {
            w.startElement("p", null);
            w.writeAttribute("class", "fr-sidemenu__title", null);
            w.writeText(label, null);
            w.endElement("p");
        }
        writeList(context, w, component);
        w.endElement("div");
        w.endElement("div");
        w.endElement("nav");
    }

    private static void writeList(FacesContext context, ResponseWriter w, UIComponent parent) throws IOException {
        w.startElement("ul", null);
        w.writeAttribute("class", "fr-sidemenu__list", null);
        for (UIComponent child : parent.getChildren()) {
            if (!child.isRendered()) {
                continue;
            }
            boolean active = containsActive(child);
            w.startElement("li", null);
            w.writeAttribute("class", classes("fr-sidemenu__item", active ? "fr-sidemenu__item--active" : null), null);
            if (child instanceof DsfrPanelMenuGroup group) {
                String collapseId = group.getClientId(context) + "-collapse";
                boolean expanded = active || bool(group, "expanded");
                w.startElement("button", null);
                w.writeAttribute("type", "button", null);
                w.writeAttribute("class", "fr-sidemenu__btn", null);
                w.writeAttribute("aria-expanded", String.valueOf(expanded), null);
                w.writeAttribute("aria-controls", collapseId, null);
                if (bool(group, "disabled")) {
                    w.writeAttribute("disabled", "disabled", null);
                }
                facetOrText(context, group, "label", str(group, "label"));
                w.endElement("button");
                w.startElement("div", null);
                w.writeAttribute("class", "fr-collapse", null);
                w.writeAttribute("id", collapseId, null);
                writeList(context, w, group);
                w.endElement("div");
            } else {
                child.encodeAll(context);
            }
            w.endElement("li");
        }
        w.endElement("ul");
    }

    private static boolean containsActive(UIComponent component) {
        if (component instanceof DsfrPanelMenuItem item) {
            return item.isRendered() && DsfrPanelMenuItemRenderer.isActive(item);
        }
        if (component instanceof DsfrPanelMenuGroup) {
            for (UIComponent child : component.getChildren()) {
                if (containsActive(child)) {
                    return true;
                }
            }
        }
        return false;
    }
}
