package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.ItemChangeEvent;
import fr.gouv.dsfr.faces.event.MethodExpressionEventListener;
import fr.gouv.dsfr.faces.event.PanelToggleEvent;
import fr.gouv.dsfr.faces.event.TreeToggleEvent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.view.facelets.ComponentConfig;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.MetaRuleset;
import jakarta.faces.view.facelets.TagAttribute;

/**
 * Tag handler of the components accepting listener attributes, set portably as method expressions (with the
 * event or without argument): {@code itemChangeListener} ({@code dsfr:tabPanel}, {@code dsfr:togglePanel},
 * {@code dsfr:accordion}) and {@code toggleListener} ({@code dsfr:collapsiblePanel}, {@code dsfr:tree},
 * {@code dsfr:treeNode}).
 */
public class DsfrEventSourceHandler extends ComponentHandler {

    private final TagAttribute itemChangeListener;
    private final TagAttribute toggleListener;

    public DsfrEventSourceHandler(ComponentConfig config) {
        super(config);
        this.itemChangeListener = getAttribute("itemChangeListener");
        this.toggleListener = getAttribute("toggleListener");
    }

    @Override
    protected MetaRuleset createMetaRuleset(Class type) {
        return super.createMetaRuleset(type).ignore("itemChangeListener").ignore("toggleListener");
    }

    @Override
    public void onComponentCreated(FaceletContext ctx, UIComponent c, UIComponent parent) {
        if (!(c instanceof DsfrEventSource source)) {
            return;
        }
        if (itemChangeListener != null) {
            source.addListener(listener(ctx, itemChangeListener, ItemChangeEvent.class));
        }
        if (toggleListener != null) {
            Class<? extends FacesEvent> event = c instanceof DsfrCollapsiblePanel ? PanelToggleEvent.class : TreeToggleEvent.class;
            source.addListener(listener(ctx, toggleListener, event));
        }
    }

    private static MethodExpressionEventListener listener(FaceletContext ctx, TagAttribute attribute,
                                                         Class<? extends FacesEvent> event) {
        return new MethodExpressionEventListener(event,
                attribute.getMethodExpression(ctx, Void.TYPE, new Class<?>[] {event}),
                attribute.getMethodExpression(ctx, Void.TYPE, new Class<?>[0]));
    }
}
