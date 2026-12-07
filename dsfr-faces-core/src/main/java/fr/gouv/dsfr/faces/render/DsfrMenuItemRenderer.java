package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrCommandLink;
import fr.gouv.dsfr.faces.component.DsfrMenuItem;
import jakarta.faces.component.UICommand;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.FacesRenderer;

/**
 * {@code <a class="fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item fr-icon-save-line
 * fr-btn--icon-left" href="#" id="form-save" onclick="…">Enregistrer</a>} (the {@code li} is written by the menu).
 * In client mode the click only runs {@code onclick}; ajax behaviors are only used in ajax mode.
 */
@FacesRenderer(componentFamily = UICommand.COMPONENT_FAMILY, rendererType = DsfrMenuItem.RENDERER_TYPE)
public class DsfrMenuItemRenderer extends DsfrCommandLinkRenderer {

    /** Base CSS classes of the link: a small tertiary button without outline (DSFR dropdown menu, beta). */
    protected String baseClass() {
        return "fr-btn fr-btn--tertiary-no-outline fr-btn--sm dsfr-faces-dropdown__item";
    }

    /** DSFR icon ({@code fr-icon-…}) on the left; image paths (RichFaces icons) are ignored. */
    protected String iconClasses(DsfrCommandLink link) {
        String icon = str(link, "icon");
        return icon != null && icon.startsWith("fr-icon-") ? icon + " fr-btn--icon-left" : null;
    }

    @Override
    protected String linkClass(DsfrCommandLink link) {
        return classes(baseClass(), iconClasses(link), str(link, "styleClass"));
    }

    /** Ajax behaviors (attached by dsfr-faces-richfaces-compat) only apply in ajax mode, known once the tree is built. */
    @Override
    protected boolean useBehaviors(DsfrCommandLink link) {
        return "ajax".equals(((DsfrMenuItem) link).resolveMode());
    }

    @Override
    protected String clickScript(FacesContext context, DsfrCommandLink link, String id) {
        return "client".equals(((DsfrMenuItem) link).resolveMode()) ? "return false" : super.clickScript(context, link, id);
    }
}
