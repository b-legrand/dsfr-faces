package fr.gouv.dsfr.showcase;

import fr.gouv.dsfr.faces.event.DropEvent;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Backing bean of richfaces/interactions.xhtml (phase 3, fourth batch): drag and drop, hot keys. */
@Named
@ViewScoped
public class DragDropDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final class Framework implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String family;
        public Framework(String name, String family) {
            this.name = name;
            this.family = family;
        }
        public String getName() {
            return name;
        }
        public String getFamily() {
            return family;
        }
    }

    private final List<Framework> source = new ArrayList<>();
    private final List<Framework> targetPhp = new ArrayList<>();
    private final List<Framework> targetJava = new ArrayList<>();
    private int saves;

    public DragDropDemo() {
        reset();
    }

    /** dropListener (the Java signature changes from org.richfaces.event.DropEvent). */
    public void processDrop(DropEvent event) {
        Framework framework = (Framework) event.getDragValue();
        source.remove(framework);
        ("PHP".equals(event.getDropValue()) ? targetPhp : targetJava).add(framework);
    }

    public void reset() {
        source.clear();
        targetPhp.clear();
        targetJava.clear();
        source.addAll(List.of(new Framework("Symfony", "php"), new Framework("Spring", "java"),
                new Framework("Laravel", "php"), new Framework("Jakarta Faces", "java")));
    }

    public void save() {
        saves++;
    }

    public int getSaves() {
        return saves;
    }

    public List<Framework> getSource() {
        return source;
    }

    public List<Framework> getTargetPhp() {
        return targetPhp;
    }

    public List<Framework> getTargetJava() {
        return targetJava;
    }
}
