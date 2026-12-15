package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:treeModelRecursiveAdaptor roots="#{fs.roots}" nodes="#{item.directories}">}: recursive nodes of a
 * {@code dsfr:tree}: {@code roots} at its first level, then {@code nodes} (evaluated with the variable of the
 * tree set to each node) for the children of each node, at any depth, before those of the nested adaptors.
 * Replaces {@code rich:treeModelRecursiveAdaptor}.
 */
@FacesComponent(DsfrTreeModelRecursiveAdaptor.COMPONENT_TYPE)
public class DsfrTreeModelRecursiveAdaptor extends DsfrTreeModelAdaptor {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.TreeModelRecursiveAdaptor";
}
