package fr.gouv.dsfr.faces.component;

import fr.gouv.dsfr.faces.Dsfr;
import jakarta.el.ELContext;
import jakarta.el.ValueExpression;
import jakarta.el.ValueReference;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.EditableValueHolder;
import jakarta.faces.component.FacesComponent;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIComponentBase;
import jakarta.faces.context.FacesContext;

import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * {@code <dsfr:graphValidator value="#{bean}" id="gv">…fields…</dsfr:graphValidator>}: Bean Validation of a
 * whole object, after the validation of the enclosed fields (cross-field constraints, e.g. a class-level
 * constraint or an {@code @AssertTrue} on a getter comparing two fields). Replaces
 * {@code rich:graphValidator}; renders only its children.
 * <p>
 * Once the fields are valid, a copy of the object receives their new values (the fields whose value
 * expression is a property of this object), then is validated: the model is only updated if the copy is
 * valid. Copy: a public {@code clone()}, else a new instance of the class (no-argument constructor) whose
 * read-write properties are copied (CDI proxies: the class of the bean). Without a copy, the object is
 * validated after the model update, as RichFaces does. Each violation is an error message for the client id
 * of the component ({@code rich:messages for="gv"}); {@code summary} replaces its summary.
 * <p>
 * Attributes: value, groups (classes, or their names separated by commas or spaces), summary. Needs a Bean
 * Validation implementation (Jakarta EE servers provide one); without it, a warning is logged and nothing is
 * validated.
 */
@FacesComponent(DsfrGraphValidator.COMPONENT_TYPE)
public class DsfrGraphValidator extends UIComponentBase {

    public static final String COMPONENT_TYPE = "fr.gouv.dsfr.GraphValidator";

    private static final Logger LOG = Logger.getLogger(DsfrGraphValidator.class.getName());

    /** Set when no copy could be made: the object is validated after the model update. */
    private transient boolean validateAfterUpdate;

    public DsfrGraphValidator() {
        setRendererType(null);
    }

    @Override
    public String getFamily() {
        return Dsfr.COMPONENT_FAMILY;
    }

    @Override
    public void processValidators(FacesContext context) {
        validateAfterUpdate = false;
        super.processValidators(context);
        if (!isRendered() || context.isValidationFailed()) {
            return;
        }
        Object bean = getAttributes().get("value");
        if (bean == null) {
            return;
        }
        Object copy = BeanCopies.copy(bean);
        if (copy == null) {
            validateAfterUpdate = true;
            return;
        }
        applyLocalValues(context, this, bean, copy);
        validate(context, copy);
    }

    @Override
    public void processUpdates(FacesContext context) {
        super.processUpdates(context);
        if (validateAfterUpdate && isRendered() && !context.isValidationFailed()) {
            validateAfterUpdate = false;
            Object bean = getAttributes().get("value");
            if (bean != null) {
                validate(context, bean);
            }
        }
    }

    /**
     * New values of the fields bound to a property of the object, set on {@code copy}: fields whose value
     * expression has the object as base, or reads a property of the expression of {@code value}
     * ({@code #{bean}} and {@code #{bean.password}}: CDI proxies may differ).
     */
    private void applyLocalValues(FacesContext context, UIComponent component, Object bean, Object copy) {
        ValueExpression beanExpression = getValueExpression("value");
        String prefix = beanExpression == null ? null : beanExpression.getExpressionString()
                .replaceFirst("^[#$]\\{\\s*", "").replaceFirst("\\s*}$", "") + ".";
        Iterator<UIComponent> children = component.getFacetsAndChildren();
        while (children.hasNext()) {
            UIComponent child = children.next();
            if (child instanceof EditableValueHolder field && field.isLocalValueSet()) {
                ValueExpression ve = child.getValueExpression("value");
                ELContext el = context.getELContext();
                ValueReference reference = ve == null ? null : ve.getValueReference(el);
                if (reference != null && reference.getProperty() != null
                        && (reference.getBase() == bean || readsProperty(ve, prefix))) {
                    try {
                        el.getELResolver().setValue(el, copy, reference.getProperty(), field.getLocalValue());
                    } catch (RuntimeException e) {
                        LOG.log(Level.FINE, "graphValidator : propriété non copiée " + reference.getProperty(), e);
                    }
                }
            }
            applyLocalValues(context, child, bean, copy);
        }
    }

    private static boolean readsProperty(ValueExpression ve, String prefix) {
        if (prefix == null) {
            return false;
        }
        String expression = ve.getExpressionString().replaceFirst("^[#$]\\{\\s*", "").replaceFirst("\\s*}$", "");
        return expression.startsWith(prefix) && expression.indexOf('.', prefix.length()) < 0
                && expression.indexOf('[', prefix.length()) < 0;
    }

    private void validate(FacesContext context, Object object) {
        List<String> violations;
        try {
            violations = BeanGraphValidation.validate(context, object, getAttributes().get("groups"));
        } catch (NoClassDefFoundError | RuntimeException e) {
            LOG.log(Level.WARNING, "graphValidator : Bean Validation indisponible, objet non validé", e);
            return;
        }
        if (violations.isEmpty()) {
            return;
        }
        Object summary = getAttributes().get("summary");
        String clientId = getClientId(context);
        for (String message : violations) {
            context.addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    summary == null || summary.toString().isBlank() ? message : summary.toString(), message));
        }
        context.validationFailed();
        context.renderResponse();
    }
}
