package fr.gouv.dsfr.showcase;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Backing bean of richfaces/sous-tableaux.xhtml: fields in a rich:collapsibleSubTable (amounts checked by Bean
 * Validation: f:validateDoubleRange rejects a BigDecimal under MyFaces 4.1).
 */
@Named
@ViewScoped
public class SubTablesDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** An expense of a trip, editable in the sub-table. */
    public static class Expense implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String day;
        @DecimalMin("0")
        @DecimalMax("1000")
        private BigDecimal amount;
        private String comment;

        Expense(String day, String amount) {
            this.day = day;
            this.amount = new BigDecimal(amount);
        }

        public String getDay() {
            return day;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }

    /** A trip: a row of the table, its expenses in the sub-table. */
    public static class Trip implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String city;
        private final List<Expense> expenses = new ArrayList<>();

        Trip(String city) {
            this.city = city;
        }

        public String getCity() {
            return city;
        }

        public List<Expense> getExpenses() {
            return expenses;
        }

        public BigDecimal getTotal() {
            return expenses.stream().map(Expense::getAmount).filter(a -> a != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private final List<Trip> trips = new ArrayList<>();
    private int saves;

    public SubTablesDemo() {
        Trip nantes = new Trip("Nantes");
        nantes.getExpenses().add(new Expense("Lundi", "25.50"));
        nantes.getExpenses().add(new Expense("Mardi", "40.00"));
        Trip lyon = new Trip("Lyon");
        lyon.getExpenses().add(new Expense("Mercredi", "12.00"));
        lyon.getExpenses().add(new Expense("Jeudi", "30.00"));
        lyon.getExpenses().add(new Expense("Vendredi", "18.25"));
        trips.add(nantes);
        trips.add(lyon);
    }

    public List<Trip> getTrips() {
        return trips;
    }

    public BigDecimal getGrandTotal() {
        return trips.stream().map(Trip::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getSaves() {
        return saves;
    }

    public void save() {
        saves++;
    }
}
