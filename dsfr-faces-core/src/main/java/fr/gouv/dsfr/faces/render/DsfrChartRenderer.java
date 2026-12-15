package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrChart;
import fr.gouv.dsfr.faces.component.DsfrChartPoint;
import fr.gouv.dsfr.faces.component.DsfrChartSeries;
import fr.gouv.dsfr.faces.component.DsfrChartXAxis;
import fr.gouv.dsfr.faces.component.DsfrChartYAxis;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * DSFR table of the data of a chart:
 * <pre>{@code
 * <div id="form-chart" class="fr-table dsfr-faces-chart"><div class="fr-table__wrapper"><div class="fr-table__container">
 *   <div class="fr-table__content"><table id="form-chart-table">
 *     <caption>Émissions (tonnes par habitant)</caption>
 *     <thead><tr><th scope="col">Année</th><th scope="col">France</th>…</tr></thead>
 *     <tbody><tr><th scope="row">1990</th><td>6.9</td>…</tr></tbody>
 *   </table></div>
 * </div></div></div>
 * }</pre>
 * The series and points are collected by a visit of the chart (which iterates {@code ui:repeat}).
 */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrChart.RENDERER_TYPE)
public class DsfrChartRenderer extends DsfrRendererBase {

    private record Series(String label, Map<String, String> points) {
    }

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        List<Series> series = new ArrayList<>();
        Map<UIComponent, Series> current = new IdentityHashMap<>();
        String[] axes = new String[2];
        VisitContext visit = VisitContext.createVisitContext(context, null, EnumSet.of(VisitHint.SKIP_UNRENDERED));
        component.visitTree(visit, (ctx, c) -> {
            if (c instanceof DsfrChartSeries s) {
                Series one = new Series(str(s, "label"), new LinkedHashMap<>());
                if (s.getAttributes().get("data") instanceof Map<?, ?> data) {
                    data.forEach((x, y) -> one.points().put(Objects.toString(x), Objects.toString(y, "")));
                }
                series.add(one);
                current.put(s, one);
            } else if (c instanceof DsfrChartPoint p) {
                for (UIComponent parent = p.getParent(); parent != null && parent != component; parent = parent.getParent()) {
                    Series owner = current.get(parent);
                    if (owner != null) {
                        owner.points().put(Objects.toString(p.getAttributes().get("x")),
                                Objects.toString(p.getAttributes().get("y"), ""));
                        break;
                    }
                }
            } else if (c instanceof DsfrChartXAxis x) {
                axes[0] = str(x, "label");
            } else if (c instanceof DsfrChartYAxis y) {
                axes[1] = str(y, "label");
            }
            return VisitResult.ACCEPT;
        });

        Set<String> xs = new LinkedHashSet<>();
        series.forEach(s -> xs.addAll(s.points().keySet()));
        String id = component.getClientId(context);
        ResponseWriter w = context.getResponseWriter();
        w.startElement("div", component);
        w.writeAttribute("id", id, null);
        w.writeAttribute("class", classes("fr-table dsfr-faces-chart", str(component, "styleClass")), null);
        for (String cssClass : List.of("fr-table__wrapper", "fr-table__container", "fr-table__content")) {
            w.startElement("div", null);
            w.writeAttribute("class", cssClass, null);
        }
        w.startElement("table", null);
        w.writeAttribute("id", id + "-table", null);
        String title = str(component, "title");
        if (!isBlank(title) || !isBlank(axes[1])) {
            w.startElement("caption", null);
            w.writeText(isBlank(title) ? axes[1] : isBlank(axes[1]) ? title : title + " (" + axes[1] + ")", null);
            w.endElement("caption");
        }
        w.startElement("thead", null);
        w.startElement("tr", null);
        cell(w, "th", "col", axes[0] == null ? "" : axes[0]);
        for (int i = 0; i < series.size(); i++) {
            String label = series.get(i).label();
            cell(w, "th", "col", isBlank(label) ? (series.size() == 1 ? "Valeur" : "Série " + (i + 1)) : label);
        }
        w.endElement("tr");
        w.endElement("thead");
        w.startElement("tbody", null);
        for (String x : xs) {
            w.startElement("tr", null);
            cell(w, "th", "row", x);
            for (Series s : series) {
                cell(w, "td", null, s.points().getOrDefault(x, ""));
            }
            w.endElement("tr");
        }
        w.endElement("tbody");
        w.endElement("table");
        for (int i = 0; i < 4; i++) {
            w.endElement("div");
        }
    }

    private static void cell(ResponseWriter w, String name, String scope, String text) throws IOException {
        w.startElement(name, null);
        attr(w, "scope", scope);
        w.writeText(text, null);
        w.endElement(name);
    }
}
