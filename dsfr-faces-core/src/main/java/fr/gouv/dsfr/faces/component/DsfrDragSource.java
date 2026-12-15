package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:dragSource type="php" dragValue="#{fm}"/>}: makes the enclosing element (its parent in the page)
 * draggable onto the {@code dsfr:dropTarget} accepting {@code type}. Replaces {@code rich:dragSource}. Keyboard:
 * the element is focusable; Enter or Space opens the list of the drop zones accepting it. {@code dragValue} is
 * evaluated on the server when dropped (in its row of a table). {@code dragIndicator}: id of a
 * {@code dsfr:dragIndicator} shown while dragging. {@code disabled}.
 */
@FacesComponent(DsfrDragSource.COMPONENT_TYPE)
public class DsfrDragSource extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.DragSource";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.DragSourceRenderer";

    public DsfrDragSource() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
