package fr.gouv.dsfr.faces.ajax;

import fr.gouv.dsfr.faces.component.DsfrAutocomplete;
import fr.gouv.dsfr.faces.component.DsfrField;
import fr.gouv.dsfr.faces.render.DsfrAutocompleteRenderer;
import jakarta.faces.FacesException;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.component.UINamingContainer;
import jakarta.faces.component.UIViewRoot;
import jakarta.faces.component.behavior.ClientBehaviorContext;
import jakarta.faces.component.visit.VisitContext;
import jakarta.faces.component.visit.VisitHint;
import jakarta.faces.component.visit.VisitResult;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.PartialResponseWriter;
import jakarta.faces.context.PartialViewContext;
import jakarta.faces.context.PartialViewContextWrapper;
import jakarta.faces.event.PhaseId;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Adds "ajaxRendered" components to every ajax response, as RichFaces did: a component whose
 * {@code ajaxRendered} attribute (or property) is {@code true} is re-rendered by every ajax request,
 * without being listed in {@code render}. {@code dsfr:messages} and {@code dsfr:message} are
 * ajaxRendered by default; any other component can opt in with {@code ajaxRendered="true"}.
 * <p>
 * {@code dsfr:field} groups are added when their field is executed (see {@link DsfrField}).
 * <p>
 * Skipped when the request renders {@code @all}, when the component is already inside a render
 * target, and when the source component carries {@code fr.gouv.dsfr.limitRender.<event>}
 * (RichFaces {@code limitRender="true"}), or, for a request without behavior event (sent directly with
 * {@code faces.ajax.request}, e.g. {@code a4j:jsFunction}), a {@code limitRender} attribute.
 */
public class DsfrPartialViewContext extends PartialViewContextWrapper {

    /** Component attribute prefix, followed by the behavior event name (action, blur...). */
    public static final String LIMIT_RENDER_ATTRIBUTE_PREFIX = "fr.gouv.dsfr.limitRender.";

    /**
     * Request parameter of a notification request (a switch done in the browser, sent to its listeners): client
     * id of the switched component.
     */
    public static final String NOTIFY_PARAM = "fr.gouv.dsfr.notify";

    /** Typing events: re-rendering the field being typed in would lose focus and caret. */
    private static final Set<String> TYPING_EVENTS = Set.of("keyup", "keydown", "keypress", "input");

    private static final Logger LOG = Logger.getLogger(DsfrPartialViewContext.class.getName());

    private final FacesContext context;
    private boolean ajaxRenderedAdded;

    public DsfrPartialViewContext(PartialViewContext wrapped, FacesContext context) {
        super(wrapped);
        this.context = context;
    }

    @Override
    public void processPartial(PhaseId phaseId) {
        if (phaseId != PhaseId.RENDER_RESPONSE && isAjaxRequest() && processNotification(phaseId)) {
            return;
        }
        if (phaseId == PhaseId.RENDER_RESPONSE && isAjaxRequest() && renderSuggestions()) {
            return;
        }
        if (phaseId == PhaseId.RENDER_RESPONSE && !ajaxRenderedAdded) {
            ajaxRenderedAdded = true;
            if (isAjaxRequest() && !isRenderAll() && !isLimitRender()) {
                addAjaxRendered();
            }
        }
        super.processPartial(phaseId);
    }

    /**
     * Suggestion request of a {@code dsfr:autocomplete}: the response updates its datalist only (no view
     * state: the view is unchanged, the decode skipped validation and model update).
     */
    private boolean renderSuggestions() {
        String clientId = context.getExternalContext().getRequestParameterMap().get(DsfrAutocomplete.REQUEST_PARAM);
        UIViewRoot root = context.getViewRoot();
        if (clientId == null || root == null) {
            return false;
        }
        boolean[] done = {false};
        root.invokeOnComponent(context, clientId, (ctx, component) -> {
            if (!(component instanceof DsfrAutocomplete auto)) {
                return;
            }
            try {
                ExternalContext ext = context.getExternalContext();
                ext.setResponseContentType("text/xml");
                ext.setResponseCharacterEncoding("UTF-8");
                ext.addResponseHeader("Cache-Control", "no-cache");
                PartialResponseWriter writer = getPartialResponseWriter();
                context.setResponseWriter(writer);
                Object submitted = auto.getSubmittedValue();
                String prefix = submitted == null ? "" : submitted.toString();
                writer.startDocument();
                writer.startUpdate(DsfrAutocompleteRenderer.listId(context, auto));
                DsfrAutocompleteRenderer.writeList(context, auto, auto.suggestions(context, prefix));
                writer.endUpdate();
                writer.endDocument();
                done[0] = true;
            } catch (IOException e) {
                throw new FacesException(e);
            }
        });
        return done[0];
    }

    /**
     * Notification request of a switch done in the browser (tabs, toggle panel, accordion, collapsible panel,
     * tree node): the switched component alone is decoded, which queues its events; nothing is validated
     * nor updated, so that the fields of the panel are not checked.
     */
    private boolean processNotification(PhaseId phaseId) {
        String clientId = context.getExternalContext().getRequestParameterMap().get(NOTIFY_PARAM);
        UIViewRoot root = context.getViewRoot();
        if (clientId == null || root == null) {
            return false;
        }
        if (phaseId == PhaseId.APPLY_REQUEST_VALUES) {
            root.invokeOnComponent(context, clientId, (ctx, component) -> component.decode(ctx));
        }
        return true;
    }

    private boolean isLimitRender() {
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        String source = params.get(ClientBehaviorContext.BEHAVIOR_SOURCE_PARAM_NAME);
        String event = params.get(ClientBehaviorContext.BEHAVIOR_EVENT_PARAM_NAME);
        UIViewRoot root = context.getViewRoot();
        if (source == null || root == null) {
            return false;
        }
        boolean[] limit = {false};
        root.invokeOnComponent(context, source, (ctx, component) -> {
            // behavior request: per event; direct faces.ajax.request (a4j:jsFunction, a4j:poll): the attribute
            Object value = component.getAttributes().get(event == null ? "limitRender" : LIMIT_RENDER_ATTRIBUTE_PREFIX + event);
            limit[0] = Boolean.TRUE.equals(value) || "true".equals(value);
        });
        return limit[0];
    }

    private void addAjaxRendered() {
        UIViewRoot root = context.getViewRoot();
        if (root == null) {
            return;
        }
        Collection<String> renderIds = getRenderIds();
        List<String> targets = renderIds.stream().filter(id -> !id.startsWith("@")).toList();
        String separator = String.valueOf(UINamingContainer.getSeparatorChar(context));
        List<String> added = new ArrayList<>();
        Collection<String> executeIds = getExecuteIds();
        Map<String, String> params = context.getExternalContext().getRequestParameterMap();
        String source = params.get(ClientBehaviorContext.BEHAVIOR_SOURCE_PARAM_NAME);
        String event = params.get(ClientBehaviorContext.BEHAVIOR_EVENT_PARAM_NAME);
        boolean typing = event != null && TYPING_EVENTS.contains(event);

        VisitContext visit = VisitContext.createVisitContext(context, null,
                EnumSet.of(VisitHint.SKIP_UNRENDERED, VisitHint.SKIP_ITERATION));
        root.visitTree(visit, (ctx, component) -> {
            if (component == root) {
                return VisitResult.ACCEPT;
            }
            String clientId = component.getClientId(context);
            for (String target : targets) {
                if (clientId.equals(target) || clientId.startsWith(target + separator)) {
                    return VisitResult.REJECT; // already rendered with its render target
                }
            }
            if (component instanceof DsfrField field) {
                UIInput input = field.getInput();
                String inputId = input == null ? null : input.getClientId(context);
                if (inputId != null && isExecuted(inputId, executeIds, separator)
                        && !(typing && inputId.equals(source))) {
                    added.add(clientId);
                    return VisitResult.REJECT;
                }
            }
            if (isAjaxRendered(component)) {
                added.add(clientId);
                return VisitResult.REJECT; // children are rendered with it
            }
            return VisitResult.ACCEPT;
        });

        if (added.isEmpty()) {
            return;
        }
        try {
            renderIds.remove("@none");
            renderIds.addAll(added);
        } catch (UnsupportedOperationException e) {
            LOG.log(Level.WARNING, "ajaxRendered ignored: the Faces implementation returned an immutable"
                    + " PartialViewContext.getRenderIds()", e);
        }
    }

    private static boolean isExecuted(String clientId, Collection<String> executeIds, String separator) {
        for (String id : executeIds) {
            if ("@all".equals(id) || clientId.equals(id) || clientId.startsWith(id + separator)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAjaxRendered(UIComponent component) {
        Object value = component.getAttributes().get("ajaxRendered");
        return Boolean.TRUE.equals(value) || "true".equals(value);
    }
}
