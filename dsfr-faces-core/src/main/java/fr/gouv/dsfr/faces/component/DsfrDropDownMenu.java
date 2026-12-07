package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:dropDownMenu label="Fichier">}: DSFR dropdown menu ("menu déroulant", beta component of the
 * DSFR, designed but not yet coded by the DSFR: markup and styles are dsfr-faces's, from the DSFR design).
 * A trigger button (optional icon, label, chevron) opens, over the page, a list of {@code dsfr:menuItem}
 * (small tertiary buttons), {@code dsfr:menuGroup} (label then items) and {@code dsfr:menuSeparator}.
 * Replaces {@code rich:dropDownMenu}. Closed by the trigger, Escape or a click outside.
 * <p>
 * DSFR guidelines: fewer than 8 items, no nested menus, not in a form for data entry (use a select).
 * <p>
 * Attributes read by the renderer: label (or facet {@code label}), icon (DSFR icon class of the trigger),
 * mode (server, ajax, client: default of the items), disabled, styleClass. {@code jointPoint},
 * {@code direction}, {@code showEvent}… are accepted and ignored.
 */
@FacesComponent(DsfrDropDownMenu.COMPONENT_TYPE)
public class DsfrDropDownMenu extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DropDownMenu";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DropDownMenuRenderer";
    public static final String GROUP_COMPONENT_TYPE = "fr.gouv.dsfr.MenuGroup";
    public static final String SEPARATOR_COMPONENT_TYPE = "fr.gouv.dsfr.MenuSeparator";

    public DsfrDropDownMenu() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
