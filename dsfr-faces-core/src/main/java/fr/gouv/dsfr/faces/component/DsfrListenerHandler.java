package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.event.ItemChangeEvent;
import fr.gouv.dsfr.faces.event.ItemChangeListener;
import fr.gouv.dsfr.faces.event.MethodExpressionEventListener;
import fr.gouv.dsfr.faces.event.PanelToggleEvent;
import fr.gouv.dsfr.faces.event.PanelToggleListener;
import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import fr.gouv.dsfr.faces.event.TreeSelectionChangeListener;
import fr.gouv.dsfr.faces.event.TreeToggleEvent;
import fr.gouv.dsfr.faces.event.TreeToggleListener;
import jakarta.el.ValueExpression;
import jakarta.faces.FacesException;
import jakarta.faces.component.UIComponent;
import jakarta.faces.event.FacesEvent;
import jakarta.faces.event.FacesListener;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.TagAttribute;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagException;
import jakarta.faces.view.facelets.TagHandler;

import java.util.List;
import java.util.Map;

/**
 * {@code dsfr:itemChangeListener}, {@code dsfr:panelToggleListener}, {@code dsfr:treeToggleListener} and
 * {@code dsfr:treeSelectionChangeListener} (and their {@code rich:} names): adds a listener to the parent
 * component, as RichFaces did. Attributes: {@code listener} (method expression, with the event or without
 * argument), {@code type} (class implementing the listener interface, instantiated once) and
 * {@code binding} (expression of a listener instance; set to the instance created from {@code type} when it
 * evaluates to null).
 */
public class DsfrListenerHandler extends TagHandler {

    /** Listener interface, event and accepted parents of each tag. */
    private record Kind(Class<? extends FacesListener> listener, Class<? extends FacesEvent> event, List<Class<?>> parents) {
    }

    private static final Map<String, Kind> KINDS = Map.of(
            "itemChangeListener", new Kind(ItemChangeListener.class, ItemChangeEvent.class,
                    List.of(DsfrTabPanel.class, DsfrTogglePanel.class, DsfrAccordion.class)),
            "panelToggleListener", new Kind(PanelToggleListener.class, PanelToggleEvent.class,
                    List.of(DsfrCollapsiblePanel.class)),
            "treeToggleListener", new Kind(TreeToggleListener.class, TreeToggleEvent.class,
                    List.of(DsfrTree.class, DsfrTreeNode.class)),
            "treeSelectionChangeListener", new Kind(TreeSelectionChangeListener.class, TreeSelectionChangeEvent.class,
                    List.of(DsfrTree.class)));

    private final Kind kind;
    private final TagAttribute listener;
    private final TagAttribute type;
    private final TagAttribute binding;

    public DsfrListenerHandler(TagConfig config) {
        super(config);
        this.kind = KINDS.get(tag.getLocalName());
        if (kind == null) {
            throw new TagException(tag, "Unknown listener tag");
        }
        this.listener = getAttribute("listener");
        this.type = getAttribute("type");
        this.binding = getAttribute("binding");
        if (listener == null && type == null && binding == null) {
            throw new TagException(tag, "One of the attributes listener, type or binding is required");
        }
    }

    @Override
    public void apply(FaceletContext ctx, UIComponent parent) {
        if (!ComponentHandler.isNew(parent)) {
            return;
        }
        if (!(parent instanceof DsfrEventSource source) || kind.parents().stream().noneMatch(c -> c.isInstance(parent))) {
            throw new TagException(tag, "Must be placed inside one of "
                    + kind.parents().stream().map(Class::getSimpleName).toList());
        }
        source.addListener(createListener(ctx));
    }

    private FacesListener createListener(FaceletContext ctx) {
        if (listener != null) {
            return new MethodExpressionEventListener(kind.event(),
                    listener.getMethodExpression(ctx, Void.TYPE, new Class<?>[] {kind.event()}),
                    listener.getMethodExpression(ctx, Void.TYPE, new Class<?>[0]));
        }
        ValueExpression bound = binding == null ? null : binding.getValueExpression(ctx, Object.class);
        Object instance = bound == null ? null : bound.getValue(ctx);
        if (instance == null) {
            if (type == null) {
                throw new TagException(tag, "binding evaluated to null and no type given");
            }
            String className = type.getValue(ctx);
            try {
                instance = Class.forName(className, true, Thread.currentThread().getContextClassLoader())
                        .getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new FacesException("Cannot instantiate the listener " + className, e);
            }
            if (bound != null) {
                bound.setValue(ctx, instance);
            }
        }
        if (!kind.listener().isInstance(instance)) {
            throw new TagException(tag, instance.getClass().getName() + " does not implement "
                    + kind.listener().getName());
        }
        return (FacesListener) instance;
    }
}
