package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.event.PanelToggleEvent;
import fr.gouv.dsfr.faces.event.PanelToggleListener;

/** rich:panelToggleListener type="…" of richfaces/ecouteurs.xhtml (was org.richfaces.event.PanelToggleListener). */
public class PanelLogger implements PanelToggleListener {

    @Override
    public void processPanelToggle(PanelToggleEvent event) {
        ListenersDemo.current().add("Panneau (type) : " + (event.getExpanded() ? "ouvert" : "fermé"));
    }
}
