package fr.gouv.dsfr.faces.component;

import jakarta.faces.component.FacesComponent;

/**
 * {@code <dsfr:list value="#{…}" var="item">}: HTML list of the rows, the children being rendered for each row.
 * Replaces {@code rich:list}. DSFR content lists are styled by the DSFR itself.
 * <p>
 * Attributes read by the renderer: type ({@code unordered} (default) → {@code ul}, {@code ordered} →
 * {@code ol}, {@code definitions} → {@code dl}, the facet {@code term} giving the {@code dt}), rows / first
 * (pagination with {@code dsfr:dataScroller}), rowKeyVar, rowClass(es), styleClass.
 */
@FacesComponent(DsfrList.COMPONENT_TYPE)
public class DsfrList extends DsfrRowsData {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.List";
    public static final String RENDERER_TYPE = "fr.gouv.dsfr.ListRenderer";

    public DsfrList() {
        setRendererType(RENDERER_TYPE);
    }
}
