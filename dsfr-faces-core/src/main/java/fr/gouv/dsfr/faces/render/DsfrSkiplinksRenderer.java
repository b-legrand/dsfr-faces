package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrFooter;
import fr.gouv.dsfr.faces.component.DsfrHeader;
import fr.gouv.dsfr.faces.component.DsfrNavigation;
import fr.gouv.dsfr.faces.component.DsfrSkiplinks;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Iterator;

/**
 * DSFR skip links:
 * <pre>{@code
 * <div id="skiplinks" class="fr-skiplinks">
 *   <nav role="navigation" aria-label="Accès rapide" class="fr-container">
 *     <ul class="fr-skiplinks__list">
 *       <li><a class="fr-link" href="#content">Contenu</a></li>
 *       <li><a class="fr-link" href="#navigation">Menu</a></li>
 *       <li><a class="fr-link" href="#header-search">Recherche</a></li>
 *       <li><a class="fr-link" href="#footer">Pied de page</a></li>
 *     </ul>
 *   </nav>
 * </div>
 * }</pre>
 * Without {@code dsfr:link} children, the links are: the content (attribute {@code content}, default
 * {@code content}), then the {@code dsfr:navigation}, the search of the {@code dsfr:header} and the
 * {@code dsfr:footer} of the view, when present.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrSkiplinks.RENDERER_TYPE)
public class DsfrSkiplinksRenderer extends DsfrLinksRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("fr-skiplinks", str(component, "styleClass")), null);
        w.startElement("nav", null);
        w.writeAttribute("role", "navigation", null);
        String label = str(component, "label");
        w.writeAttribute("aria-label", isBlank(label) ? "Accès rapide" : label, null);
        w.writeAttribute("class", "fr-container", null);
        w.startElement("ul", null);
        w.writeAttribute("class", "fr-skiplinks__list", null);

        var links = links(component);
        if (links.isEmpty()) {
            String content = str(component, "content");
            item(w, "#" + (isBlank(content) ? "content" : content), "Contenu");
            UIComponent root = context.getViewRoot();
            UIComponent navigation = find(root, DsfrNavigation.class);
            if (navigation != null) {
                item(w, "#" + navigation.getClientId(context), "Menu");
            }
            UIComponent header = find(root, DsfrHeader.class);
            UIComponent search = header == null ? null : header.getFacet("search");
            if (search != null && search.isRendered()) {
                item(w, "#" + DsfrHeaderRenderer.searchId(context, header), "Recherche");
            }
            UIComponent footer = find(root, DsfrFooter.class);
            if (footer != null) {
                item(w, "#" + footer.getClientId(context), "Pied de page");
            }
        } else {
            for (UIComponent link : links) {
                w.startElement("li", null);
                writeLink(context, link, "fr-link", href(context, link), false);
                w.endElement("li");
            }
        }
        w.endElement("ul");
        w.endElement("nav");
        w.endElement("div");
    }

    private static void item(ResponseWriter w, String href, String text) throws IOException {
        w.startElement("li", null);
        w.startElement("a", null);
        w.writeAttribute("class", "fr-link", null);
        w.writeAttribute("href", href, null);
        w.writeText(text, null);
        w.endElement("a");
        w.endElement("li");
    }

    /** First rendered component of this type in the view (depth first, facets included). */
    private static UIComponent find(UIComponent component, Class<?> type) {
        if (!component.isRendered()) {
            return null;
        }
        if (type.isInstance(component)) {
            return component;
        }
        Iterator<UIComponent> kids = component.getFacetsAndChildren();
        while (kids.hasNext()) {
            UIComponent found = find(kids.next(), type);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
