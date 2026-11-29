package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrNavigation;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;

/**
 * DSFR main navigation; a link with links inside is a submenu:
 * <pre>{@code
 * <nav id="navigation" class="fr-nav" role="navigation" aria-label="Menu principal">
 *   <ul class="fr-nav__list">
 *     <li class="fr-nav__item"><a class="fr-nav__link" href="…" aria-current="page">Accueil</a></li>
 *     <li class="fr-nav__item">
 *       <button id="navigation-pages" class="fr-nav__btn" type="button" aria-expanded="false"
 *               aria-controls="navigation-pages-menu">Pages</button>
 *       <div class="fr-collapse fr-menu" id="navigation-pages-menu">
 *         <ul class="fr-menu__list"><li><a class="fr-nav__link" href="…">Page</a></li></ul>
 *       </div>
 *     </li>
 *   </ul>
 * </nav>
 * }</pre>
 * The submenu button gets {@code aria-current="true"} when one of its links is the current page.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrNavigation.RENDERER_TYPE)
public class DsfrNavigationRenderer extends DsfrLinksRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("nav", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("fr-nav", str(component, "styleClass")), null);
        w.writeAttribute("role", "navigation", null);
        String label = str(component, "label");
        w.writeAttribute("aria-label", isBlank(label) ? "Menu principal" : label, null);
        w.startElement("ul", null);
        w.writeAttribute("class", "fr-nav__list", null);
        for (UIComponent link : links(component)) {
            w.startElement("li", null);
            w.writeAttribute("class", "fr-nav__item", null);
            List<UIComponent> submenu = links(link);
            if (submenu.isEmpty()) {
                writeLink(context, link, "fr-nav__link", href(context, link), isCurrent(context, link));
            } else {
                writeSubmenu(context, link, submenu);
            }
            w.endElement("li");
        }
        w.endElement("ul");
        w.endElement("nav");
    }

    private static void writeSubmenu(FacesContext context, UIComponent link, List<UIComponent> submenu)
            throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String id = link.getClientId(context);
        String menuId = id + "-menu";
        w.startElement("button", link);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-nav__btn", str(link, "styleClass")), null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("aria-expanded", "false", null);
        w.writeAttribute("aria-controls", menuId, null);
        if (isCurrent(context, link)) {
            w.writeAttribute("aria-current", "true", null);
        }
        String value = str(link, "value");
        if (value != null) {
            w.writeText(value, null);
        }
        w.endElement("button");
        w.startElement("div", null);
        w.writeAttribute("class", "fr-collapse fr-menu", null);
        w.writeAttribute("id", menuId, null);
        w.startElement("ul", null);
        w.writeAttribute("class", "fr-menu__list", null);
        for (UIComponent item : submenu) {
            w.startElement("li", null);
            writeLink(context, item, "fr-nav__link", href(context, item), isCurrent(context, item));
            w.endElement("li");
        }
        w.endElement("ul");
        w.endElement("div");
    }
}
