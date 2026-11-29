package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrFooter;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;

/**
 * DSFR footer:
 * <pre>{@code
 * <footer id="footer" class="fr-footer" role="contentinfo">
 *   <div class="fr-container">
 *     <div class="fr-footer__body">
 *       <div class="fr-footer__brand fr-enlarge-link">
 *         <a href="/app/" title="Retour à l’accueil du site - République Française"><p class="fr-logo">…</p></a>
 *       </div>
 *       <div class="fr-footer__content">
 *         <p class="fr-footer__content-desc">description</p>
 *         <ul class="fr-footer__content-list">…info.gouv.fr, service-public.gouv.fr, legifrance.gouv.fr, data.gouv.fr…</ul>
 *       </div>
 *     </div>
 *     <div class="fr-footer__bottom">
 *       <ul class="fr-footer__bottom-list">
 *         <li class="fr-footer__bottom-item"><a class="fr-footer__bottom-link" href="…">Accessibilité : …</a></li>
 *       </ul>
 *       <div class="fr-footer__bottom-copy"><p>…licence etalab-2.0…</p></div>
 *     </div>
 *   </div>
 * </footer>
 * }</pre>
 * With an operator logo, the Marianne block is not a link and the home link is on the operator logo.
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrFooter.RENDERER_TYPE)
public class DsfrFooterRenderer extends DsfrLinksRendererBase {

    private static final String[][] GOV_LINKS = {
            {"info.gouv.fr", "https://info.gouv.fr"},
            {"service-public.gouv.fr", "https://service-public.gouv.fr"},
            {"legifrance.gouv.fr", "https://legifrance.gouv.fr"},
            {"data.gouv.fr", "https://data.gouv.fr"},
    };

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String logo = str(component, "logo");
        String operator = str(component, "operatorSrc");
        String home = homeHref(context, component);
        String homeTitle = str(component, "homeTitle");
        if (isBlank(homeTitle)) {
            homeTitle = "Retour à l’accueil du site - " + logoText(logo);
        }

        w.startElement("footer", component);
        w.writeAttribute("id", component.getClientId(context), null);
        w.writeAttribute("class", classes("fr-footer", str(component, "styleClass")), null);
        w.writeAttribute("role", "contentinfo", null);
        start(w, "div", "fr-container");
        start(w, "div", "fr-footer__body");

        start(w, "div", "fr-footer__brand fr-enlarge-link");
        if (isBlank(operator)) {
            startLink(w, null, home, homeTitle);
            writeLogo(w, logo);
            w.endElement("a");
        } else {
            writeLogo(w, logo);
            startLink(w, "fr-footer__brand-link", home, homeTitle);
            DsfrHeaderRenderer.writeOperator(w, component, "fr-footer__logo");
            w.endElement("a");
        }
        w.endElement("div");

        start(w, "div", "fr-footer__content");
        UIComponent descriptionFacet = component.getFacet("description");
        String description = str(component, "description");
        if ((descriptionFacet != null && descriptionFacet.isRendered()) || !isBlank(description)) {
            start(w, "p", "fr-footer__content-desc");
            facetOrText(context, component, "description", description);
            w.endElement("p");
        }
        Object govLinks = component.getAttributes().get("govLinks");
        if (govLinks == null || Boolean.TRUE.equals(govLinks) || "true".equals(govLinks)) {
            start(w, "ul", "fr-footer__content-list");
            for (String[] link : GOV_LINKS) {
                start(w, "li", "fr-footer__content-item");
                startLink(w, "fr-footer__content-link", link[1], link[0] + " - nouvelle fenêtre");
                w.writeAttribute("target", "_blank", null);
                w.writeAttribute("rel", "noopener external", null);
                w.writeText(link[0], null);
                w.endElement("a");
                w.endElement("li");
            }
            w.endElement("ul");
        }
        w.endElement("div"); // content
        w.endElement("div"); // body

        List<UIComponent> links = links(component);
        UIComponent copy = component.getFacet("copy");
        Object license = component.getAttributes().get("license");
        boolean defaultLicense = license == null || Boolean.TRUE.equals(license) || "true".equals(license);
        boolean hasCopy = (copy != null && copy.isRendered()) || defaultLicense;
        if (!links.isEmpty() || hasCopy) {
            writeBottom(context, links, copy, hasCopy);
        }
        w.endElement("div"); // container
        w.endElement("footer");
    }

    private static void writeBottom(FacesContext context, List<UIComponent> links, UIComponent copy,
            boolean hasCopy) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        start(w, "div", "fr-footer__bottom");
        if (!links.isEmpty()) {
            start(w, "ul", "fr-footer__bottom-list");
            for (UIComponent link : links) {
                start(w, "li", "fr-footer__bottom-item");
                writeLink(context, link, "fr-footer__bottom-link", href(context, link), isCurrent(context, link));
                w.endElement("li");
            }
            w.endElement("ul");
        }
        if (hasCopy) {
            start(w, "div", "fr-footer__bottom-copy");
            if (copy != null && copy.isRendered()) {
                copy.encodeAll(context);
            } else {
                w.startElement("p", null);
                w.writeText("Sauf mention explicite de propriété intellectuelle détenue par des tiers, les contenus"
                        + " de ce site sont proposés sous ", null);
                startLink(w, null, "https://github.com/etalab/licence-ouverte/blob/master/LO.md",
                        "Licence etalab - nouvelle fenêtre");
                w.writeAttribute("target", "_blank", null);
                w.writeAttribute("rel", "noopener external", null);
                w.writeText("licence etalab-2.0", null);
                w.endElement("a");
                w.endElement("p");
            }
            w.endElement("div");
        }
        w.endElement("div"); // bottom
    }

    private static void start(ResponseWriter w, String element, String cssClass) throws IOException {
        w.startElement(element, null);
        w.writeAttribute("class", cssClass, null);
    }

    private static void startLink(ResponseWriter w, String cssClass, String href, String title) throws IOException {
        w.startElement("a", null);
        attr(w, "class", cssClass);
        w.writeAttribute("href", href, null);
        w.writeAttribute("title", title, null);
    }
}
