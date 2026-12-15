package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.component.DsfrTree;
import fr.gouv.dsfr.faces.event.ItemChangeEvent;
import fr.gouv.dsfr.faces.event.PanelToggleEvent;
import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import fr.gouv.dsfr.faces.event.TreeToggleEvent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import javax.swing.tree.TreeNode;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Backing bean of richfaces/ecouteurs.xhtml: the RichFaces listener tags and attributes (itemChangeListener,
 * panelToggleListener, treeToggleListener, treeSelectionChangeListener, toggleListener), with the dsfr-faces
 * imports instead of org.richfaces.event.
 */
@Named
@ViewScoped
public class ListenersDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<String> log = new ArrayList<>();
    private String name;

    /** The bean of the current view, for the listeners given by class (type attribute). */
    static ListenersDemo current() {
        FacesContext context = FacesContext.getCurrentInstance();
        return context.getApplication().evaluateExpressionGet(context, "#{listenersDemo}", ListenersDemo.class);
    }

    void add(String line) {
        log.add(line);
    }

    public List<String> getLog() {
        return log;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void tabChanged(ItemChangeEvent event) {
        add("Onglet : " + event.getOldItemName() + " → " + event.getNewItemName());
    }

    public void stepChanged(ItemChangeEvent event) {
        add("Étape : " + event.getOldItemName() + " → " + event.getNewItemName());
    }

    public void panelToggled(PanelToggleEvent event) {
        add("Panneau " + (event.getExpanded() ? "ouvert" : "fermé"));
    }

    public void nodeToggled(TreeToggleEvent event) {
        DsfrTree tree = (DsfrTree) event.getComponent();
        TreeNode node = (TreeNode) tree.getRowData();
        add("Nœud " + node + (event.isExpanded() ? " ouvert" : " fermé"));
    }

    /** toggleListener of a treeNode, without argument. */
    public void countryToggled() {
        add("Pays basculé");
    }

    public void selectionChanged(TreeSelectionChangeEvent event) {
        add("Sélection : " + event.getNewSelection());
    }

    public void save() {
        add("Enregistré : " + name);
    }
}
