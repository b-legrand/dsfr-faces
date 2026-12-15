package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.component.DsfrTree;
import fr.gouv.dsfr.faces.event.TreeSelectionChangeEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import javax.swing.tree.TreeNode;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Backing bean of richfaces/arbres.xhtml (phase 3, fourth batch). The selection listener is that of the
 * RichFaces showcase, with the dsfr-faces imports (TreeSelectionChangeEvent, DsfrTree instead of AbstractTree).
 */
@Named
@ViewScoped
public class TreeDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<TreeNode> rootNodes = new ArrayList<>();
    private TreeNode currentSelection;
    private int selections;

    public TreeDemo() {
        PlaceNode france = new PlaceNode(null, "country", "France", 0);
        Map<String, PlaceNode> departments = new LinkedHashMap<>();
        for (Commune commune : new Communes().getAll()) {
            PlaceNode department = departments.computeIfAbsent(commune.getDepartment(),
                    name -> new PlaceNode(france, "department", name, 0));
            new PlaceNode(department, "commune", commune.getName(), commune.getPopulation());
        }
        rootNodes.add(france);
    }

    public void selectionChanged(TreeSelectionChangeEvent selectionChangeEvent) {
        // considering only single selection
        List<Object> selection = new ArrayList<>(selectionChangeEvent.getNewSelection());
        Object currentSelectionKey = selection.get(0);
        DsfrTree tree = (DsfrTree) selectionChangeEvent.getSource();

        Object storedKey = tree.getRowKey();
        tree.setRowKey(currentSelectionKey);
        currentSelection = (TreeNode) tree.getRowData();
        tree.setRowKey(storedKey);
        selections++;
    }

    public List<TreeNode> getRootNodes() {
        return rootNodes;
    }

    public TreeNode getCurrentSelection() {
        return currentSelection;
    }

    public int getSelections() {
        return selections;
    }
}
