package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:toolbar>}: horizontal bar of buttons, links, menus or fields, with {@code dsfr:toolbarGroup}
 * groups ({@code location="right"} pushes a group to the right). Replaces {@code rich:toolbar} /
 * {@code rich:toolbarGroup}; no DSFR equivalent (layout from dsfr-faces.css).
 * <p>
 * Attributes read by the renderer: styleClass ({@code height}, {@code itemSeparator} are accepted and
 * ignored); on groups: location (left, right), styleClass.
 */
@FacesComponent(DsfrToolbar.COMPONENT_TYPE)
public class DsfrToolbar extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.Toolbar";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.ToolbarRenderer";

    public DsfrToolbar() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
