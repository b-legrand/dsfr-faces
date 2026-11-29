package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrHeader;
import fr.gouv.dsfr.faces.component.DsfrNavigation;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.List;

/**
 * DSFR header:
 * <pre>{@code
 * <header id="header" role="banner" class="fr-header">
 *   <div class="fr-header__body"><div class="fr-container"><div class="fr-header__body-row">
 *     <div class="fr-header__brand fr-enlarge-link">
 *       <div class="fr-header__brand-top">
 *         <div class="fr-header__logo"><p class="fr-logo">République<br>Française</p></div>
 *         <div class="fr-header__operator">…</div>                       (operatorSrc)
 *         <div class="fr-header__navbar">                                  (search, menu)
 *           <button class="fr-btn--search fr-btn" aria-controls="header-search" …>Rechercher</button>
 *           <button class="fr-btn--menu fr-btn" aria-controls="header-menu" …>Menu</button>
 *         </div>
 *       </div>
 *       <div class="fr-header__service">                                   (serviceTitle)
 *         <a href="/app/" title="Accueil - Service - République Française">
 *           <p class="fr-header__service-title">Service</p></a>
 *         <p class="fr-header__service-tagline">Précisions</p>
 *       </div>
 *     </div>
 *     <div class="fr-header__tools">
 *       <div class="fr-header__tools-links"><ul class="fr-btns-group"><li><a class="fr-btn …">…</a></li></ul></div>
 *       <div class="fr-header__search fr-modal" id="header-search" …>…facet search…</div>
 *     </div>
 *   </div></div></div>
 *   <div class="fr-header__menu fr-modal" id="header-menu" aria-labelledby="header-menu-button">
 *     <div class="fr-container">
 *       <button class="fr-btn--close fr-btn" aria-controls="header-menu" title="Fermer">Fermer</button>
 *       <div class="fr-header__menu-links"></div>                          (tool links, copied by the DSFR JS)
 *       <nav class="fr-nav" …>…</nav>                                      (child dsfr:navigation)
 *     </div>
 *   </div>
 * </header>
 * }</pre>
 * The home link is on the operator logo if any, otherwise on the service name, otherwise on the logo
 * ({@code fr-enlarge-link} makes the whole block clickable).
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrHeader.RENDERER_TYPE)
public class DsfrHeaderRenderer extends DsfrLinksRendererBase {

    static String searchId(FacesContext context, UIComponent header) {
        return header.getClientId(context) + "-search";
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        String id = component.getClientId(context);
        String menuId = id + "-menu";
        String searchId = searchId(context, component);
        List<UIComponent> tools = links(component);
        UIComponent navigation = navigation(component);
        UIComponent search = component.getFacet("search");
        boolean hasSearch = search != null && search.isRendered();
        boolean hasMenu = navigation != null || !tools.isEmpty();

        String logo = str(component, "logo");
        String service = str(component, "serviceTitle");
        String operator = str(component, "operatorSrc");
        String home = homeHref(context, component);
        String homeTitle = str(component, "homeTitle");
        if (isBlank(homeTitle)) {
            homeTitle = "Accueil - " + (isBlank(service) ? "" : service + " - ") + logoText(logo);
        }

        w.startElement("header", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("role", "banner", null);
        w.writeAttribute("class", classes("fr-header", str(component, "styleClass")), null);
        start(w, "div", "fr-header__body");
        start(w, "div", "fr-container");
        start(w, "div", "fr-header__body-row");
        start(w, "div", "fr-header__brand fr-enlarge-link");
        start(w, "div", "fr-header__brand-top");

        start(w, "div", "fr-header__logo");
        if (isBlank(operator) && isBlank(service)) {
            startHome(w, home, homeTitle);
            writeLogo(w, logo);
            w.endElement("a");
        } else {
            writeLogo(w, logo);
        }
        w.endElement("div");

        if (!isBlank(operator)) {
            start(w, "div", "fr-header__operator");
            startHome(w, home, homeTitle);
            writeOperator(w, component, "fr-responsive-img");
            w.endElement("a");
            w.endElement("div");
        }

        if (hasSearch || hasMenu) {
            start(w, "div", "fr-header__navbar");
            if (hasSearch) {
                navbarButton(w, searchId, "fr-btn--search fr-btn", "Rechercher");
            }
            if (hasMenu) {
                navbarButton(w, menuId, "fr-btn--menu fr-btn", "Menu");
            }
            w.endElement("div");
        }
        w.endElement("div"); // brand-top

        if (!isBlank(service)) {
            start(w, "div", "fr-header__service");
            if (isBlank(operator)) {
                startHome(w, home, homeTitle);
            }
            start(w, "p", "fr-header__service-title");
            w.writeText(service, null);
            w.endElement("p");
            if (isBlank(operator)) {
                w.endElement("a");
            }
            String tagline = str(component, "serviceTagline");
            if (!isBlank(tagline)) {
                start(w, "p", "fr-header__service-tagline");
                w.writeText(tagline, null);
                w.endElement("p");
            }
            w.endElement("div");
        }
        w.endElement("div"); // brand

        if (!tools.isEmpty() || hasSearch) {
            start(w, "div", "fr-header__tools");
            if (!tools.isEmpty()) {
                start(w, "div", "fr-header__tools-links");
                start(w, "ul", "fr-btns-group");
                for (UIComponent link : tools) {
                    w.startElement("li", null);
                    writeLink(context, link, classes("fr-btn", str(link, "icon")), href(context, link),
                            isCurrent(context, link));
                    w.endElement("li");
                }
                w.endElement("ul");
                w.endElement("div");
            }
            if (hasSearch) {
                w.startElement("div", null);
                w.writeAttribute("class", "fr-header__search fr-modal", null);
                w.writeAttribute("id", searchId, null);
                w.writeAttribute("aria-labelledby", searchId + "-button", null);
                start(w, "div", "fr-container fr-container-lg--fluid");
                closeButton(w, searchId);
                search.encodeAll(context);
                w.endElement("div");
                w.endElement("div");
            }
            w.endElement("div");
        }
        w.endElement("div"); // body-row
        w.endElement("div"); // container
        w.endElement("div"); // body

        if (hasMenu) {
            w.startElement("div", null);
            w.writeAttribute("class", "fr-header__menu fr-modal", null);
            w.writeAttribute("id", menuId, null);
            w.writeAttribute("aria-labelledby", menuId + "-button", null);
            start(w, "div", "fr-container");
            closeButton(w, menuId);
            start(w, "div", "fr-header__menu-links");
            w.endElement("div");
            if (navigation != null) {
                navigation.encodeAll(context);
            }
            w.endElement("div");
            w.endElement("div");
        }
        w.endElement("header");
    }

    private static UIComponent navigation(UIComponent header) {
        for (UIComponent child : header.getChildren()) {
            if (child instanceof DsfrNavigation && child.isRendered()) {
                return child;
            }
        }
        return null;
    }

    private static void start(ResponseWriter w, String element, String cssClass) throws IOException {
        w.startElement(element, null);
        w.writeAttribute("class", cssClass, null);
    }

    private static void startHome(ResponseWriter w, String href, String title) throws IOException {
        w.startElement("a", null);
        w.writeAttribute("href", href, null);
        w.writeAttribute("title", title, null);
    }

    static void writeOperator(ResponseWriter w, UIComponent component, String cssClass) throws IOException {
        w.startElement("img", null);
        w.writeAttribute("class", cssClass, null);
        String style = str(component, "operatorStyle");
        w.writeAttribute("style", isBlank(style) ? "max-width:9.0625rem;" : style, null);
        w.writeAttribute("src", str(component, "operatorSrc"), null);
        String alt = str(component, "operatorAlt");
        w.writeAttribute("alt", alt == null ? "" : alt, null);
        w.endElement("img");
    }

    private static void navbarButton(ResponseWriter w, String controls, String cssClass, String text)
            throws IOException {
        w.startElement("button", null);
        w.writeAttribute("data-fr-opened", "false", null);
        w.writeAttribute("aria-controls", controls, null);
        w.writeAttribute("title", text, null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("id", controls + "-button", null);
        w.writeAttribute("class", cssClass, null);
        w.writeText(text, null);
        w.endElement("button");
    }

    private static void closeButton(ResponseWriter w, String controls) throws IOException {
        w.startElement("button", null);
        w.writeAttribute("aria-controls", controls, null);
        w.writeAttribute("title", "Fermer", null);
        w.writeAttribute("type", "button", null);
        w.writeAttribute("class", "fr-btn--close fr-btn", null);
        w.writeText("Fermer", null);
        w.endElement("button");
    }
}
