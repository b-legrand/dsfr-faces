package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.FileUploadEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of {@code dsfr:fileUpload} (and {@code rich:fileUpload}): {@code fileUploadListener} is a method
 * expression {@code void method(FileUploadEvent)}, set portably.
 */
public class DsfrFileUploadHandler extends ComponentHandler {

    private final TagAttribute listener;

    public DsfrFileUploadHandler(ComponentConfig config) {
        super(config);
        this.listener = getAttribute("fileUploadListener");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("fileUploadListener");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (listener != null && c instanceof DsfrFileUpload upload) {
            upload.setFileUploadListener(listener.getMethodExpression(ctx, Void.TYPE,
                    new Class<?>[] {FileUploadEvent.class}));
        }
    }
}
