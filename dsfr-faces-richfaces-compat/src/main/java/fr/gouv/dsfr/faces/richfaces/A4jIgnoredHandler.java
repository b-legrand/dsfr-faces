package fr.gouv.dsfr.faces.richfaces;

import jakarta.faces.application.ProjectStage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.view.facelets.FaceletContext;
import jakarta.faces.view.facelets.TagConfig;
import jakarta.faces.view.facelets.TagHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * {@code a4j:queue}, {@code a4j:attachQueue}, {@code a4j:log}: accepted so that the page loads, and ignored.
 * Requests are not queued nor delayed by them (the Faces implementation already sends one ajax request at a
 * time); there is no ajax log panel. One warning per tag, in Development stage.
 */
public class A4jIgnoredHandler extends TagHandler {

    private static final Logger LOG = Logger.getLogger(A4jIgnoredHandler.class.getName());
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

    public A4jIgnoredHandler(TagConfig config) {
        super(config);
    }

    @Override
    public void apply(FaceletContext ctx, UIComponent parent) {
        if (ctx.getFacesContext().isProjectStage(ProjectStage.Development) && WARNED.add(tag.getLocation().toString())) {
            LOG.warning(() -> tag + " : balise ignorée par dsfr-faces (sans équivalent ; les requêtes ajax ne sont"
                    + " ni mises en file ni retardées, pas de journal ajax)");
        }
    }
}
