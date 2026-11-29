package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrBreadcrumb;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;

/**
 * DSFR breadcrumb; the last link is the current page (no href):
 * <pre>{@code
 * <nav id="breadcrumb" role="navigation" class="fr-breadcrumb" aria-label="vous êtes ici :">
 *   <button type="button" class="fr-breadcrumb__button" aria-expanded="false"
 *           aria-controls="breadcrumb-list">Voir le fil d’Ariane</button>
 *   <div class="fr-collapse" id="breadcrumb-list">
 *     <ol class="fr-breadcrumb__list">
 *       <li><a class="fr-breadcrumb__link" href="…">Accueil</a></li>
 *       <li><a class="fr-breadcrumb__link" aria-current="page">Page actuelle</a></li>
 *     </ol>
 *   </div>
 * </nav>
 * }</pre>
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrBreadcrumb.RENDERER_TYPE)
public class DsfrBreadcrumbRenderer extends DsfrLinksRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String id = component.getClientId(context);
        String listId = id + "-list";
        w.startElement("nav", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("role", "navigation", null);
        w.writeAttribute("class", classes("fr-breadcrumb", str(component, "styleClass")), null);
        String label = str(component, "label");
        w.writeAttribute("aria-label", isBlank(label) ? "vous êtes ici :" : label, null);
        w.startElement("button", null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("class", "fr-breadcrumb__button", null);
        w.writeAttribute("aria-expanded", "false", null);
        w.writeAttribute("aria-controls", listId, null);
        String button = str(component, "buttonLabel");
        w.writeText(isBlank(button) ? "Voir le fil d’Ariane" : button, null);
        w.endElement("button");
        w.startElement("div", null);
        w.writeAttribute("class", "fr-collapse", null);
        w.writeAttribute("id", listId, null);
        w.startElement("ol", null);
        w.writeAttribute("class", "fr-breadcrumb__list", null);
        List<UIComponent> links = links(component);
        for (int i = 0; i < links.size(); i++) {
            UIComponent link = links.get(i);
            boolean last = i == links.size() - 1;
            w.startElement("li", null);
            writeLink(context, link, "fr-breadcrumb__link", last ? null : href(context, link), last);
            w.endElement("li");
        }
        w.endElement("ol");
        w.endElement("div");
        w.endElement("nav");
    }
}
