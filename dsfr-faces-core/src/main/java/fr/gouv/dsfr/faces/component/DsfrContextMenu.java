package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:contextMenu target="pic">}: menu opened over the page, at the pointer, on an event of its target
 * ({@code showEvent}, default {@code contextmenu}: right click, menu key or Shift+F10). Replaces
 * {@code rich:contextMenu}. Same items as {@code dsfr:dropDownMenu} ({@code dsfr:menuItem},
 * {@code dsfr:menuGroup}, {@code dsfr:menuSeparator}) and the same rendering, without a trigger button (DSFR
 * dropdown menu, beta). Closed by Escape (focus back to the target), a click outside or on an item.
 * <p>
 * Attributes read by the renderer: target (id, RichFaces lookup; default: the parent component), showEvent,
 * mode (server, ajax, client: default of the items), disabled, styleClass. JavaScript API
 * ({@code #{rich:component('menu')}}): {@code show(event)}, {@code hide()}. {@code attached},
 * {@code direction}, {@code jointPoint}, {@code hideDelay}… are accepted and ignored.
 */
@FacesComponent(DsfrContextMenu.COMPONENT_TYPE)
public class DsfrContextMenu extends DsfrDropDownMenu {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.ContextMenu";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.ContextMenuRenderer";

    public DsfrContextMenu() {
        setRendererType(RENDERER_TYPE);
    }
}
