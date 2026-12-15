package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.UIComponent;
import jakarta.faces.component.behavior.ClientBehavior;
import jakarta.faces.component.behavior.ClientBehaviorHolder;
import jakarta.faces.view.facelets.ComponentHandler;
import jakarta.faces.view.facelets.CompositeFaceletHandler;
import jakarta.faces.view.facelets.DelegatingMetaTagHandler;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.FaceletHandler;
import jakarta.faces.view.facelets.Tag;
import jakarta.faces.view.facelets.TagAttribute;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Tag handler of {@code rich:componentControl} and {@code rich:toggleControl}: adds the behavior to the
 * parent for {@code event} (default: the parent's default event, or click). The {@code a4j:param} /
 * {@code f:param} children of {@code rich:componentControl} are read as its parameters, not added to the tree.
 */
public class RichControlHandler extends TagHandler {

    private static final Logger LOG = Logger.getLogger(RichControlHandler.class.getName());

    public RichControlHandler(TagConfig config) {
        super(config);
    }

    @Override
    public void apply(FaceletContext ctx, UIComponent parent) {
        if (parent == null || !ComponentHandler.isNew(parent)) {
            return;
        }
        if (!(parent instanceof ClientBehaviorHolder holder)) {
            LOG.warning(() -> tag + " : le parent " + parent.getClass().getSimpleName()
                    + " n'accepte pas de comportement client, balise ignorée");
            return;
        }
        String event = string(ctx, "event");
        if (event == null) {
            event = holder.getDefaultEventName() != null ? holder.getDefaultEventName() : "click";
        }
        if (!holder.getEventNames().contains(event)) {
            String e = event;
            LOG.warning(() -> tag + " : événement « " + e + " » non pris en charge par le parent, balise ignorée");
            return;
        }
        holder.addClientBehavior(event, create(ctx));
    }

    private ClientBehavior create(FaceletContext ctx) {
        if ("toggleControl".equals(tag.getLocalName())) {
            RichToggleControl control = new RichToggleControl();
            String disable = string(ctx, "disableDefault");
            control.configure(new RichToggleControl.Settings(string(ctx, "targetPanel"), string(ctx, "targetItem"),
                    disable == null || Boolean.parseBoolean(disable)));
            return control;
        }
        RichComponentControl control = new RichComponentControl();
        control.configure(new RichComponentControl.Settings(string(ctx, "target"), string(ctx, "selector"),
                string(ctx, "operation"), string(ctx, "onbeforeoperation"), params(ctx, nextHandler)));
        return control;
    }

    private String string(FaceletContext ctx, String name) {
        TagAttribute attribute = getAttribute(name);
        if (attribute == null) {
            return null;
        }
        String value = attribute.getValue(ctx);
        return value == null || value.isBlank() ? null : value;
    }

    /** a4j:param / f:param children, in order (other children are ignored). */
    private static List<RichComponentControl.Param> params(FaceletContext ctx, FaceletHandler handler) {
        List<RichComponentControl.Param> params = new ArrayList<>();
        if (handler instanceof CompositeFaceletHandler composite) {
            for (FaceletHandler child : composite.getHandlers()) {
                params.addAll(params(ctx, child));
            }
        } else if (handler instanceof RichHashParamHandler hash) {
            List<RichComponentControl.Entry> entries = new ArrayList<>();
            hashEntries(ctx, hash.children(), entries);
            params.add(new RichComponentControl.Param(new RichComponentControl.Hash(entries), true));
        } else if (handler instanceof DelegatingMetaTagHandler meta && "param".equals(meta.getTag().getLocalName())) {
            Tag param = meta.getTag();
            Object v = value(ctx, param);
            if (v != null) {
                params.add(new RichComponentControl.Param(v, noEscape(ctx, param)));
            }
        }
        return params;
    }

    /** Named a4j:param / f:param children of a rich:hashParam. */
    private static void hashEntries(FaceletContext ctx, FaceletHandler handler, List<RichComponentControl.Entry> entries) {
        if (handler instanceof CompositeFaceletHandler composite) {
            for (FaceletHandler child : composite.getHandlers()) {
                hashEntries(ctx, child, entries);
            }
        } else if (handler instanceof DelegatingMetaTagHandler meta && "param".equals(meta.getTag().getLocalName())) {
            Tag param = meta.getTag();
            TagAttribute name = param.getAttributes().get("name");
            Object v = value(ctx, param);
            if (name != null && v != null) {
                entries.add(new RichComponentControl.Entry(name.getValue(ctx), v, noEscape(ctx, param)));
            }
        }
    }

    private static Object value(FaceletContext ctx, Tag param) {
        TagAttribute value = param.getAttributes().get("value");
        return value == null ? null
                : value.isLiteral() ? value.getValue() : value.getValueExpression(ctx, Object.class);
    }

    private static boolean noEscape(FaceletContext ctx, Tag param) {
        TagAttribute noEscape = param.getAttributes().get("noEscape");
        return noEscape != null && noEscape.getBoolean(ctx);
    }
}
