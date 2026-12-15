package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIData;
import jakarta.faces.model.ArrayDataModel;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;
import jakarta.faces.model.ScalarDataModel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * {@code <dsfr:collapsibleSubTable value="#{row.items}" var="item">}: child of a {@code dsfr:dataTable}, rendered
 * after the cells of each row of the table as more rows of the same table ({@code dsfr:column} children; then a
 * row of their {@code footer} facets and the {@code footer} facet of the sub-table). Replaces
 * {@code rich:collapsibleSubTable}. {@code expanded} (default true): shown on load; a
 * {@code dsfr:collapsibleSubTableToggler} shows and hides it in the browser. {@code rows}: maximum rows. Its
 * components work as in the table: one client id per row of the table and of the sub-table, decoded, validated
 * and updated for each of them (the table processes its sub-tables after its columns, see {@link DsfrDataTable}).
 */
@FacesComponent(DsfrCollapsibleSubTable.COMPONENT_TYPE)
public class DsfrCollapsibleSubTable extends UIData {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.CollapsibleSubTable";

    private transient Object modelValue;
    private transient DataModel<?> model;

    public DsfrCollapsibleSubTable() {
        setRendererType(null);
    }

    /** Rebuilt when the value changes, i.e. for each row of the enclosing table. */
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    protected DataModel getDataModel() {
        Object value = getValue();
        if (model != null && value == modelValue) {
            return model;
        }
        modelValue = value;
        if (value == null) {
            model = new ListDataModel<>(List.of());
        } else if (value instanceof DataModel<?> dataModel) {
            model = dataModel;
        } else if (value instanceof List<?> list) {
            model = new ListDataModel(list);
        } else if (value instanceof Collection<?> collection) {
            model = new ListDataModel<>(new ArrayList<>(collection));
        } else if (value.getClass().isArray() && !value.getClass().getComponentType().isPrimitive()) {
            model = new ArrayDataModel<>((Object[]) value);
        } else {
            model = new ScalarDataModel<>(value);
        }
        return model;
    }

    /** {@code expanded}, true by default. */
    public boolean initiallyExpanded() {
        Object expanded = getAttributes().get("expanded");
        return expanded == null || Boolean.TRUE.equals(expanded) || "true".equals(expanded.toString());
    }
}
