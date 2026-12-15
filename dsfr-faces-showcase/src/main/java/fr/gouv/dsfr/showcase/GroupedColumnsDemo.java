package fr.gouv.dsfr.showcase;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Backing bean of richfaces/colonnes-groupees.xhtml: rich:columnGroup in the body of a table. */
@Named
@ViewScoped
public class GroupedColumnsDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** A commune with an editable comment. */
    public static class Row implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String name;
        private final String department;
        private final int population;
        private String comment;

        Row(Commune commune) {
            this.name = commune.getName();
            this.department = commune.getDepartment();
            this.population = commune.getPopulation();
        }

        public String getName() {
            return name;
        }

        public String getDepartment() {
            return department;
        }

        public int getPopulation() {
            return population;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private int saves;

    public GroupedColumnsDemo() {
        for (Commune commune : new Communes().getAll().subList(0, 4)) {
            rows.add(new Row(commune));
        }
    }

    public List<Row> getRows() {
        return rows;
    }

    /** Comments entered, as "commune : comment". */
    public List<String> getComments() {
        return rows.stream().filter(r -> r.getComment() != null && !r.getComment().isBlank())
                .map(r -> r.getName() + " : " + r.getComment()).toList();
    }

    public int getSaves() {
        return saves;
    }

    public void save() {
        saves++;
    }
}
