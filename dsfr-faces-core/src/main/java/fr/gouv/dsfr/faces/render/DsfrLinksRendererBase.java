package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrLink;
import jakarta.faces.application.Application;
import jakarta.faces.application.ConfigurableNavigationHandler;
import jakarta.faces.application.NavigationCase;
import jakarta.faces.application.NavigationHandler;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIParameter;
import jakarta.faces.component.UIViewRoot;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Helpers for the components made of {@code dsfr:link} items (skiplinks, header, navigation, breadcrumb,
 * footer): URL of a link ({@code href}, or {@code outcome} resolved like {@code h:link}), current page
 * detection, and the anchor itself.
 */
public abstract class DsfrLinksRendererBase extends DsfrRendererBase {

    private static final Logger LOG = Logger.getLogger(DsfrLinksRendererBase.class.getName());

    /** Default logo text of the Marianne block. */
    protected static final String DEFAULT_LOGO = "République\nFrançaise";

    /** Rendered {@code dsfr:link} children. */
    protected static List<UIComponent> links(UIComponent parent) {
        List<UIComponent> links = new ArrayList<>();
        for (UIComponent child : parent.getChildren()) {
            if (child instanceof DsfrLink && child.isRendered()) {
                links.add(child);
            }
        }
        return links;
    }

    /** URL of a link, or {@code null} (no href: current page of a breadcrumb, submenu…). */
    protected static String href(FacesContext context, UIComponent link) {
        String fragment = str(link, "fragment");
        String suffix = isBlank(fragment) ? "" : "#" + fragment;
        String outcome = str(link, "outcome");
        if (!isBlank(outcome)) {
            NavigationCase navigation = navigationCase(context, outcome);
            if (navigation == null) {
                LOG.warning(() -> "dsfr:link " + link.getClientId(context) + " : outcome « " + outcome
                        + " » sans règle de navigation");
                return "#" + (isBlank(fragment) ? "" : fragment);
            }
            Map<String, List<String>> params = new LinkedHashMap<>(navigation.getParameters() == null
                    ? Map.of() : navigation.getParameters());
            for (UIComponent child : link.getChildren()) {
                if (child instanceof UIParameter param && !param.isDisable() && param.getName() != null) {
                    Object value = param.getValue();
                    params.computeIfAbsent(param.getName(), n -> new ArrayList<>())
                            .add(value == null ? "" : value.toString());
                }
            }
            String url = context.getApplication().getViewHandler().getBookmarkableURL(context,
                    navigation.getToViewId(context), params,
                    bool(link, "includeViewParams") || navigation.isIncludeViewParams());
            return url + suffix;
        }
        String href = str(link, "href");
        if (!isBlank(href)) {
            return href + suffix;
        }
        return isBlank(fragment) ? null : suffix;
    }

    private static NavigationCase navigationCase(FacesContext context, String outcome) {
        Application application = context.getApplication();
        NavigationHandler handler = application.getNavigationHandler();
        if (handler instanceof ConfigurableNavigationHandler configurable) {
            return configurable.getNavigationCase(context, null, outcome);
        }
        return null;
    }

    /**
     * Current page: attribute {@code current} if set; otherwise true when the {@code outcome} leads to the
     * current view, or when one of the nested links (submenu) is current.
     */
    protected static boolean isCurrent(FacesContext context, UIComponent link) {
        Object current = link.getAttributes().get("current");
        if (current != null) {
            return Boolean.TRUE.equals(current) || "true".equals(current);
        }
        String outcome = str(link, "outcome");
        UIViewRoot view = context.getViewRoot();
        if (!isBlank(outcome) && view != null) {
            NavigationCase navigation = navigationCase(context, outcome);
            if (navigation != null && view.getViewId().equals(navigation.getToViewId(context))) {
                return true;
            }
        }
        for (UIComponent child : links(link)) {
            if (isCurrent(context, child)) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@code <a id class href title target rel aria-current>value</a>}. The id is written only when set in
     * the page. A link opening a new window gets {@code rel="noopener"} and, without title, the DSFR title
     * « libellé - nouvelle fenêtre ».
     */
    protected static void writeLink(FacesContext context, UIComponent link, String cssClass, String href,
            boolean current) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        w.startElement("a", link);
        String id = link.getId();
        if (id != null && !id.startsWith(UIViewRoot.UNIQUE_ID_PREFIX)) {
            w.writeAttribute("id", link.getClientId(context), null);
        }
        attr(w, "class", classes(cssClass, str(link, "styleClass")));
        if (href != null) {
            w.writeAttribute("href", href, null);
        }
        String value = str(link, "value");
        String target = str(link, "target");
        String title = str(link, "title");
        if ("_blank".equals(target)) {
            w.writeAttribute("target", target, null);
            w.writeAttribute("rel", "noopener", null);
            if (isBlank(title) && !isBlank(value)) {
                title = value + " - nouvelle fenêtre";
            }
        } else {
            attr(w, "target", target);
        }
        attr(w, "title", title);
        if (current) {
            w.writeAttribute("aria-current", "page", null);
        }
        if (value != null) {
            w.writeText(value, null);
        }
        w.endElement("a");
    }

    /** {@code fr-icon-…} class and its position modifier ({@code fr-link--icon-left} / {@code fr-btn--icon-left}). */
    protected static String icon(UIComponent link, String block) {
        String icon = str(link, "icon");
        if (isBlank(icon)) {
            return null;
        }
        return icon + " " + block + "--icon-" + ("right".equals(str(link, "iconPosition")) ? "right" : "left");
    }

    /** {@code <p class="fr-logo">République<br>Française</p>}: lines separated by a line break or "\n". */
    protected static void writeLogo(ResponseWriter w, String logo) throws IOException {
        w.startElement("p", null);
        w.writeAttribute("class", "fr-logo", null);
        String[] lines = (isBlank(logo) ? DEFAULT_LOGO : logo).split("\\\\n|\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                w.startElement("br", null);
                w.endElement("br");
            }
            w.writeText(lines[i].trim(), null);
        }
        w.endElement("p");
    }

    /** {@code homeHref}, by default the root of the application. */
    protected static String homeHref(FacesContext context, UIComponent component) {
        String href = str(component, "homeHref");
        return isBlank(href) ? context.getExternalContext().getRequestContextPath() + "/" : href;
    }

    /** Clean text for a title attribute (logo lines joined). */
    protected static String logoText(String logo) {
        return (isBlank(logo) ? DEFAULT_LOGO : logo).replaceAll("\\s*(\\\\n|\\r?\\n)\\s*", " ").trim();
    }
}
