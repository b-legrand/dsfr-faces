package fr.gouv.dsfr.faces.richfaces;

import jakarta.el.ValueExpression;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.TagAttribute;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagHandler;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;

/**
 * {@code <rich:placeholder value="jj/mm/aaaa"/>} inside a field: sets the HTML {@code placeholder} of the
 * parent, through its {@code placeholder} property when it has one ({@code dsfr:inputText}…), otherwise as a
 * pass-through attribute ({@code h:inputText}, {@code h:inputTextarea}…). {@code selector} is not supported.
 */
public class RichPlaceholderHandler extends TagHandler {

    private final TagAttribute value;

    public RichPlaceholderHandler(TagConfig config) {
        super(config);
        this.value = getRequiredAttribute("value");
    }

    @Override
    public void apply(FaceletContext ctx, UIComponent parent) {
        if (parent == null || !ComponentHandler.isNew(parent)) {
            return;
        }
        ValueExpression expression = value.getValueExpression(ctx, String.class);
        if (hasPlaceholderProperty(parent)) {
            parent.setValueExpression("placeholder", expression);
        } else {
            parent.getPassThroughAttributes().put("placeholder", expression);
        }
    }

    private static boolean hasPlaceholderProperty(UIComponent component) {
        try {
            for (PropertyDescriptor property : Introspector.getBeanInfo(component.getClass()).getPropertyDescriptors()) {
                if ("placeholder".equals(property.getName()) && property.getWriteMethod() != null) {
                    return true;
                }
            }
        } catch (IntrospectionException e) {
            return false;
        }
        return false;
    }
}
