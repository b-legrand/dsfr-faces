package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponentBase;

/**
 * {@code <dsfr:treeModelAdaptor nodes="#{item.files}"><dsfr:treeNode>…</dsfr:treeNode></dsfr:treeModelAdaptor>}:
 * nodes of a {@code dsfr:tree} taken from a collection (or the values of a map, or an array) evaluated with
 * the variable of the tree set to the parent node ({@code null} at the first level). Their content is its
 * {@code dsfr:treeNode}; nested adaptors give their children. Replaces {@code rich:treeModelAdaptor}.
 * {@code leaf="true"}: no children.
 */
@FacesComponent(DsfrTreeModelAdaptor.COMPONENT_TYPE)
public class DsfrTreeModelAdaptor extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.TreeModelAdaptor";

    public DsfrTreeModelAdaptor() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }
}
