package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.event.FacesListener;

/**
 * {@code <dsfr:treeNode type="country">#{node.name}</dsfr:treeNode>}: content of the nodes of a
 * {@code dsfr:tree} whose type ({@code nodeType} of the tree) is {@code type}, or of the nodes produced by the
 * enclosing {@code dsfr:treeModelAdaptor}. Replaces {@code rich:treeNode}. While the tree iterates its nodes,
 * it is rendered (and processed) only for its own nodes. {@code iconExpanded}, {@code iconCollapsed},
 * {@code iconLeaf}, {@code expanded}… are accepted and ignored.
 */
@FacesComponent(DsfrTreeNode.COMPONENT_TYPE)
public class DsfrTreeNode extends UIComponentBase implements DsfrEventSource {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.TreeNode";

    public DsfrTreeNode() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public boolean isRendered() {
        if (!super.isRendered()) {
            return false;
        }
        DsfrTree tree = tree();
        return tree == null || tree.getRowIndex() < 0 || tree.isCurrentNode(this);
    }

    /** The rendered attribute alone, whatever the current row. */
    boolean isRenderedAttribute() {
        return super.isRendered();
    }

    private DsfrTree tree() {
        for (UIComponent parent = getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof DsfrTree tree) {
                return tree;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ listeners (DsfrEventSource)

    @Override
    public void addListener(FacesListener listener) {
        addFacesListener(listener);
    }

    @Override
    public void removeListener(FacesListener listener) {
        removeFacesListener(listener);
    }

    @Override
    public FacesListener[] getListeners(Class<? extends FacesListener> type) {
        return getFacesListeners(type);
    }
}
