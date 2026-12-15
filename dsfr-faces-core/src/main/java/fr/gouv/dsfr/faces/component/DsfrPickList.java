package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UISelectMany;
import jakarta.faces.component.behavior.ClientBehaviorHolder;

import java.util.Collection;

/**
 * {@code <dsfr:pickList value="#{bean.chosen}"><f:selectItems …/></dsfr:pickList>}: two DSFR lists (native
 * {@code select multiple}): available items and chosen items, with buttons to move them (Ajouter, Tout
 * ajouter, Retirer, Tout retirer; Premier, Monter, Descendre, Dernier with {@code orderable}). Replaces
 * {@code rich:pickList}. The value is the list of the chosen items, in the order of the second list
 * (array, {@code List}, {@code Set}…, converted as {@code dsfr:selectManyCheckbox}).
 * <p>
 * Attributes read by the renderer: label (legend of the group), hint, sourceCaption, targetCaption, orderable,
 * size (lines of the lists, default 8), disabled, styleClass, and the button texts addText, addAllText,
 * removeText, removeAllText, upTopText, upText, downText, downBottomText. With {@code var} and
 * {@code rich:column} children, the text of each item is that of its columns. Without JavaScript the chosen
 * items are kept as they are. {@code listWidth}, {@code listHeight}, {@code switchByClick}… are accepted and
 * ignored.
 */
@FacesComponent(DsfrPickList.COMPONENT_TYPE)
public class DsfrPickList extends UISelectMany implements ClientBehaviorHolder {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.PickList";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.PickListRenderer";

    public DsfrPickList() {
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
