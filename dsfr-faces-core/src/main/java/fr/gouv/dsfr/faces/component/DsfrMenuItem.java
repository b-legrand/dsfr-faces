package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;

/**
 * {@code <dsfr:menuItem label="…" action="…">}: item of a {@code dsfr:dropDownMenu} (small tertiary button
 * without outline, as in the DSFR dropdown menu, beta). Replaces {@code rich:menuItem}. A {@code dsfr:commandLink}: {@code action},
 * {@code actionListener}, {@code f:param}, {@code onclick}, {@code disabled}.
 * <p>
 * {@code mode} (own attribute, else that of the menu): {@code server} (default) submits the form,
 * {@code ajax} (with dsfr-faces-richfaces-compat: RichFaces ajax attributes {@code render},
 * {@code execute}…) sends an ajax request, {@code client} only runs {@code onclick}. The mode inherited from the menu is resolved
 * when rendering, the tree being complete then. {@code icon}: only DSFR icon classes ({@code fr-icon-…}) are
 * rendered; image paths are ignored.
 */
@FacesComponent(DsfrMenuItem.COMPONENT_TYPE)
public class DsfrMenuItem extends DsfrCommandLink {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.MenuItem";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.MenuItemRenderer";

    public DsfrMenuItem() {
        setRendererType(RENDERER_TYPE);
    }

    /** {@code value}, or the RichFaces attribute {@code label}. */
    @Override
    public Object getValue() {
        Object value = super.getValue();
        return value != null ? value : getStateHelper().eval("label");
    }

    public void setLabel(String label) {
        getStateHelper().put("label", label);
    }

    /**
     * server, ajax or client: attribute {@code mode}, else that of the enclosing menu ({@code mode} of a
     * dsfr:dropDownMenu, {@code itemMode} then {@code mode} of a dsfr:panelMenu), else server.
     */
    public String resolveMode() {
        Object mode = getAttributes().get("mode");
        if (mode != null && !mode.toString().isBlank()) {
            return mode.toString();
        }
        return menuMode(getParent(), "itemMode");
    }

    /** Mode inherited from the menu enclosing {@code component}. */
    public static String menuMode(UIComponent component, String panelMenuAttribute) {
        for (UIComponent parent = component; parent != null; parent = parent.getParent()) {
            if (parent instanceof DsfrDropDownMenu || parent instanceof DsfrPanelMenu) {
                Object mode = parent instanceof DsfrPanelMenu ? parent.getAttributes().get(panelMenuAttribute) : null;
                if (mode == null || mode.toString().isBlank()) {
                    mode = parent.getAttributes().get("mode");
                }
                return mode == null || mode.toString().isBlank() ? "server" : mode.toString();
            }
        }
        return "server";
    }
}
