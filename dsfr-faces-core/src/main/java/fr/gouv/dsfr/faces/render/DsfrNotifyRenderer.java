package fr.gouv.dsfr.faces.render;

import fr.gouv.dsfr.faces.Dsfr;
import fr.gouv.dsfr.faces.component.DsfrNotify;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import java.io.IOException;
import java.util.Set;

/** See {@link DsfrNotifyRendererBase}. */
@FacesRenderer(componentFamily = Dsfr.COMPONENT_FAMILY, rendererType = DsfrNotify.RENDERER_TYPE)
public class DsfrNotifyRenderer extends DsfrNotifyRendererBase {

    private static final Set<String> SEVERITIES = Set.of("info", "success", "warning", "error");

    @Override
    public void encodeEnd(FacesContext context, UIComponent component) throws IOException {
        ResponseWriter w = context.getResponseWriter();
        startPlaceholder(context, component);
        String severity = str(component, "severity");
        writeAlert(w, component, severity != null && SEVERITIES.contains(severity) ? severity : "info",
                str(component, "summary"), str(component, "detail"));
        w.endElement("div");
    }
}
