package fr.gouv.dsfr.faces.richfaces;

import fr.gouv.dsfr.faces.component.DsfrAccordion;
import fr.gouv.dsfr.faces.component.DsfrTabPanel;
import fr.gouv.dsfr.faces.component.DsfrTogglePanel;
import fr.gouv.dsfr.faces.util.Components;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.behavior.ClientBehaviorContext;
import jakarta.faces.context.FacesContext;

import java.io.Serializable;
import java.util.logging.Logger;

/**
 * {@code <rich:toggleControl targetPanel="panel" targetItem="@next"/>}: on an event of the parent, switches a
 * {@code rich:togglePanel} (or {@code rich:tabPanel}, {@code rich:accordion}) to an item: a name or
 * {@code @first}, {@code @prev}, {@code @next} (default), {@code @last}. Without {@code targetPanel}: the
 * enclosing panel. {@code disableDefault} (default true) cancels the default action of the parent.
 */
public class RichToggleControl extends RichControlBehavior {

    private static final Logger LOG = Logger.getLogger(RichToggleControl.class.getName());

    record Settings(String targetPanel, String targetItem, boolean disableDefault) implements Serializable {
    }

    private Settings settings = new Settings(null, null, true);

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
        UIComponent panel = settings.targetPanel() == null || settings.targetPanel().isBlank()
                ? enclosingPanel(from)
                : Components.find(context, from, settings.targetPanel());
        if (panel == null) {
            LOG.warning(() -> "rich:toggleControl de " + from.getClientId(context) + " : panneau "
                    + (settings.targetPanel() == null ? "englobant" : "« " + settings.targetPanel() + " »")
                    + " introuvable");
            return null;
        }
        String item = settings.targetItem() == null || settings.targetItem().isBlank() ? "@next" : settings.targetItem();
        return "RichFaces.component(" + js(panel.getClientId(context)) + ").switchToItem(" + js(item) + ");"
                + (settings.disableDefault() ? "return false;" : "");
    }

    private static UIComponent enclosingPanel(UIComponent component) {
        for (UIComponent c = component.getParent(); c != null; c = c.getParent()) {
            if (c instanceof DsfrTogglePanel || c instanceof DsfrTabPanel || c instanceof DsfrAccordion) {
                return c;
            }
        }
        return null;
    }
}
