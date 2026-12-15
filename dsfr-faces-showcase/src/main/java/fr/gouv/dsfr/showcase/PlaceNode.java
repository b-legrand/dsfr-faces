package fr.gouv.dsfr.showcase;

import javax.swing.tree.TreeNode;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/** Node of the demo tree (javax.swing.tree.TreeNode, as in the RichFaces showcase): country, department, commune. */
public class PlaceNode implements TreeNode, Serializable {

    private static final long serialVersionUID = 1L;

    private final String type;
    private final String name;
    private final int population;
    private final PlaceNode parent;
    private final List<PlaceNode> children = new ArrayList<>();

    public PlaceNode(PlaceNode parent, String type, String name, int population) {
        this.parent = parent;
        this.type = type;
        this.name = name;
        this.population = population;
        if (parent != null) {
            parent.children.add(this);
        }
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getPopulation() {
        return population;
    }

    @Override
    public TreeNode getChildAt(int childIndex) {
        return children.get(childIndex);
    }

    @Override
    public int getChildCount() {
        return children.size();
    }

    @Override
    public TreeNode getParent() {
        return parent;
    }

    @Override
    public int getIndex(TreeNode node) {
        return children.indexOf(node);
    }

    @Override
    public boolean getAllowsChildren() {
        return !"commune".equals(type);
    }

    @Override
    public boolean isLeaf() {
        return children.isEmpty();
    }

    @Override
    public Enumeration<? extends TreeNode> children() {
        return Collections.enumeration(children);
    }

    @Override
    public String toString() {
        return name;
    }
}
