package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * {@code rich:menuItem} / {@code rich:panelMenuItem}: in ajax mode (attribute {@code mode}, else the mode of
 * the menu: {@code mode} of {@code rich:dropDownMenu}, {@code itemMode} / {@code mode} of
 * {@code rich:panelMenu}), an ajax behavior on {@code action} built from the RichFaces attributes
 * ({@code render}, {@code execute} (default {@code @form}), {@code oncomplete}…), as for
 * {@code a4j:commandLink}. Other modes: those attributes are ignored.
 */
public class RichMenuItemHandler extends ComponentHandler {

    public RichMenuItemHandler(ComponentConfig config) {
        super(config);
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        MetaRuleset rules = super.createMetaRuleset(type);
        for (String attribute : AjaxSupport.COMMAND_ATTRIBUTES) {
            rules.ignore(attribute);
        }
        return rules;
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        // The mode of the menu may not be known yet: Mojarra attaches a component to its parent only after its
        // children, so an item in a group does not reach the menu here. The behavior is attached unless the item
        // itself says otherwise; the renderer only uses it when the mode resolved on the built tree is ajax.
        TagAttribute modeAttribute = getAttribute("mode");
        String mode = modeAttribute == null ? null : modeAttribute.getValue(ctx);
        if (mode == null || mode.isBlank() || "ajax".equals(mode)) {
            AjaxSupport.attach(ctx, tag, this::getAttribute, c, "action", AjaxIds.REGION_OR_FORM, false);
        }
    }
}
