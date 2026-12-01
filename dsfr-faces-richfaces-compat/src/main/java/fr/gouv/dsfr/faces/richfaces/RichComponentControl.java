package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.util.Components;
import jakarta.el.ValueExpression;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.behavior.ClientBehaviorContext;
import jakarta.faces.context.FacesContext;

import java.io.Serializable;
import java.util.List;
import java.util.StringJoiner;

/**
 * {@code <rich:componentControl target="popup" operation="show" event="click"/>}: calls a JavaScript API
 * method of other components ({@code RichFaces.component(id).operation(params…)}) on an event of the
 * parent, then cancels the default action (like RichFaces). Targets: space or comma separated ids (RichFaces
 * lookup) and/or a CSS {@code selector}. Parameters: {@code a4j:param} / {@code f:param} children, in order
 * ({@code noEscape="true"}: JavaScript expression, e.g. {@code event}). Operations available:
 * see richfaces.js ({@code show}, {@code hide}, {@code switchToItem}, {@code switchPanel}).
 */
public class RichComponentControl extends RichControlBehavior {

    /** A parameter: literal or expression value, or JavaScript code (noEscape). */
    record Param(Object value, boolean noEscape) implements Serializable {
    }

    record Settings(String target, String selector, String operation, String onbeforeoperation,
                    List<Param> params) implements Serializable {
    }

    private Settings settings = new Settings(null, null, null, null, List.of());

    void configure(Settings settings) {
        this.settings = settings;
    }

    @Override
    protected Serializable settings() {
        return settings;
    }

    @Override
    protected void restoreSettings(Serializable settings) {
        this.settings = (Settings) settings;
    }

    @Override
    public String getScript(ClientBehaviorContext behaviorContext) {
        FacesContext context = behaviorContext.getFacesContext();
        UIComponent from = behaviorContext.getComponent();
        StringJoiner targets = new StringJoiner(",", "[", "]");
        if (settings.target() != null) {
            for (String id : settings.target().trim().split("[\\s,]+")) {
                if (!id.isEmpty()) {
                    UIComponent found = Components.find(context, from, id);
                    targets.add(js(found == null ? id : found.getClientId(context)));
                }
            }
        }
        StringJoiner params = new StringJoiner(",", "[", "]");
        for (Param param : settings.params()) {
            Object value = param.value() instanceof ValueExpression ve ? ve.getValue(context.getELContext()) : param.value();
            String text = value == null ? "" : value.toString();
            params.add(param.noEscape() ? "(" + (text.isBlank() ? "undefined" : text) + ")" : js(text));
        }
        StringBuilder script = new StringBuilder("RichFaces.ui.ComponentControl.execute(event,{target:")
                .append(targets)
                .append(",operation:").append(js(settings.operation() == null ? "" : settings.operation()))
                .append(",params:").append(params);
        if (settings.selector() != null && !settings.selector().isBlank()) {
            script.append(",selector:").append(js(settings.selector()));
        }
        if (settings.onbeforeoperation() != null && !settings.onbeforeoperation().isBlank()) {
            script.append(",onbeforeoperation:function(event){").append(settings.onbeforeoperation()).append('}');
        }
        return script.append("});return false;").toString();
    }
}
