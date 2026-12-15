package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.event.ItemChangeEvent;
import fr.gouv.dsfr.faces.event.ItemChangeListener;

/** rich:itemChangeListener type="…" of richfaces/ecouteurs.xhtml (was org.richfaces.event.ItemChangeListener). */
public class AccordionLogger implements ItemChangeListener {

    @Override
    public void processItemChange(ItemChangeEvent event) {
        ListenersDemo.current().add("Question : " + event.getOldItemName() + " → " + event.getNewItemName());
    }
}
