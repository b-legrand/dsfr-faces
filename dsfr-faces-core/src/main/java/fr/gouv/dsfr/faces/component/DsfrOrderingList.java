package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;

/**
 * {@code <dsfr:orderingList value="#{bean.items}" var="i" itemLabel="#{i.name}"/>}: DSFR list (native
 * {@code select multiple}) of the items of the value, with buttons to reorder the selected ones (Premier,
 * Monter, Descendre, Dernier). Replaces {@code rich:orderingList}. The value (array or {@code List}) is
 * written back in the new order. Items: the value itself ({@code itemValue} and {@code itemLabel} evaluated
 * with {@code var}), or {@code f:selectItems}.
 * <p>
 * Attributes read by the renderer: label, hint, caption, size (lines, default 8), disabled, styleClass and the
 * button texts upTopText, upText, downText, downBottomText. With {@code var} and {@code rich:column}
 * children, the text of each item is that of its columns.
 */
@FacesComponent(DsfrOrderingList.COMPONENT_TYPE)
public class DsfrOrderingList extends UIInput implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.OrderingList";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.OrderingListRenderer";

    public DsfrOrderingList() {
        setRendererType(RENDERER_TYPE);
    }

    @Override
    public Collection<String> getEventNames() {
        return FieldEvents.NAMES;
    }

    @Override
    public String getDefaultEventName() {
        return FieldEvents.DEFAULT;
    }
}
