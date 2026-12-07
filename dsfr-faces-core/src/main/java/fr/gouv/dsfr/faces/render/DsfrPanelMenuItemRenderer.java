package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.component.DsfrCommandLink;
import fr.gouv.dsfr.faces.component.DsfrPanelMenu;
import fr.gouv.dsfr.faces.component.DsfrPanelMenuItem;
import jakarta.faces.component.UICommand;
import jakarta.faces.context.FacesContext;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Objects;

/** {@code <a class="fr-sidemenu__link" href="#" aria-current="page" …>…</a>} (the {@code li} is written by the menu). */
@FacesRenderer(componentFamily = UICommand.COMPONENT_FAMILY, rendererType = DsfrPanelMenuItem.RENDERER_TYPE)
public class DsfrPanelMenuItemRenderer extends DsfrMenuItemRenderer {

    @Override
    protected String baseClass() {
        return "fr-sidemenu__link";
    }

    @Override
    protected String iconClasses(DsfrCommandLink link) {
        return null; // no icons in the DSFR side menu
    }

    static boolean isActive(DsfrPanelMenuItem item) {
        DsfrPanelMenu menu = item.getPanelMenu();
        return menu != null && Objects.equals(menu.getActiveItem(), item.getName());
    }

    @Override
    protected void writeLinkAttributes(FacesContext context, DsfrCommandLink link) throws IOException {
        if (isActive((DsfrPanelMenuItem) link)) {
            context.getResponseWriter().writeAttribute("aria-current", "page", null);
        }
    }
}
