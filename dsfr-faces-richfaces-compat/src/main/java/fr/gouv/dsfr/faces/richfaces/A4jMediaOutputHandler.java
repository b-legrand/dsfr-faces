package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

import java.io.OutputStream;

/** Tag handler of {@code a4j:mediaOutput}: {@code createContent} as a method expression, set portably. */
public class A4jMediaOutputHandler extends ComponentHandler {

    private final TagAttribute createContent;

    public A4jMediaOutputHandler(ComponentConfig config) {
        super(config);
        this.createContent = getRequiredAttribute("createContent");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("createContent");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (c instanceof A4jMediaOutput media) {
            media.setCreateContent(createContent.getMethodExpression(ctx, Void.TYPE,
                    new Class<?>[] {OutputStream.class, Object.class}));
        }
    }
}
