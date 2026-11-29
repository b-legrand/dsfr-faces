package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrLink;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;

/**
 * {@code dsfr:link} alone (outside the layout components, which render their links themselves).
 * {@code aria-current="page"} only with {@code current="true"}:
 * <pre>{@code <a id="help" class="fr-link fr-icon-question-line fr-link--icon-left" href="/app/aide.xhtml">Aide</a>}</pre>
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrLink.RENDERER_TYPE)
public class DsfrLinkRenderer extends DsfrLinksRendererBase {

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        // alone, only an explicit current="true" (a link to the page itself is not the current page of a menu)
        writeLink(context, component, classes("fr-link", icon(component, "fr-link")), href(context, component),
                bool(component, "current"));
    }
}
