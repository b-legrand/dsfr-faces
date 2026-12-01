package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.component.behavior.ClientBehaviorBase;
import jakarta.faces.context.FacesContext;

import java.io.Serializable;

/**
 * Base of {@code rich:componentControl} and {@code rich:toggleControl}: a client behavior (no request) whose
 * settings are plain values captured when the tag is applied; saved in full when the state is not partial.
 */
abstract class RichControlBehavior extends ClientBehaviorBase {

    /** Settings of the behavior, set by its tag handler. */
    protected abstract Serializable settings();

    protected abstract void restoreSettings(Serializable settings);

    @Override
    public Object saveState(FacesContext context) {
        Object parent = super.saveState(context);
        if (initialStateMarked() && parent == null) {
            return null;
        }
        return new Object[] {parent, settings()};
    }

    @Override
    public void restoreState(FacesContext context, Object state) {
        if (state instanceof Object[] values) {
            super.restoreState(context, values[0]);
            restoreSettings((Serializable) values[1]);
        }
    }

    /** Single-quoted JavaScript string literal. */
    static String js(String s) {
        return "'" + s.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n").replace("\r", "") + "'";
    }
}
