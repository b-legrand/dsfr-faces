package fr.gouv.dsfr.showcase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data of richfaces/tableaux.xhtml (phase 3, fourth batch): expenses per city, chart series. */
@Named
@ApplicationScoped
public class TablesDemo {

    public static final class Expense {
        private final String day;
        private final double meals;
        private final double hotels;
        private final double transport;
        public Expense(String day, double meals, double hotels, double transport) {
            this.day = day;
            this.meals = meals;
            this.hotels = hotels;
            this.transport = transport;
        }
        public String getDay() {
            return day;
        }
        public double getMeals() {
            return meals;
        }
        public double getHotels() {
            return hotels;
        }
        public double getTransport() {
            return transport;
        }
        public double getTotal() {
            return meals + hotels + transport;
        }
    }

    public static final class Report {
        private final String city;
        private final List<Expense> items;
        public Report(String city, List<Expense> items) {
            this.city = city;
            this.items = items;
        }
        public String getCity() {
            return city;
        }
        public List<Expense> getItems() {
            return items;
        }
        public double getTotalMeals() {
            return items.stream().mapToDouble(Expense::getMeals).sum();
        }
        public double getTotalHotels() {
            return items.stream().mapToDouble(Expense::getHotels).sum();
        }
        public double getTotalTransport() {
            return items.stream().mapToDouble(Expense::getTransport).sum();
        }
        public double getTotal() {
            return items.stream().mapToDouble(Expense::getTotal).sum();
        }
        public int getCount() {
            return items.size();
        }
    }

    public static final class Point {
        private final int year;
        private final double tons;
        public Point(int year, double tons) {
            this.year = year;
            this.tons = tons;
        }
        public int getYear() {
            return year;
        }
        public double getTons() {
            return tons;
        }
    }

    public static final class Series {
        private final String name;
        private final List<Point> data;
        public Series(String name, List<Point> data) {
            this.name = name;
            this.data = data;
        }
        public String getName() {
            return name;
        }
        public List<Point> getData() {
            return data;
        }
    }

    private final List<Report> records = List.of(
            new Report("Nantes", List.of(new Expense("Lundi", 25, 90, 30), new Expense("Mardi", 30, 90, 12))),
            new Report("Lyon", List.of(new Expense("Mercredi", 28, 110, 45))));

    private final List<Series> countries = List.of(
            new Series("France", List.of(new Point(1990, 6.9), new Point(2000, 6.3), new Point(2010, 5.6))),
            new Series("Allemagne", List.of(new Point(1990, 12.9), new Point(2000, 10.6), new Point(2010, 9.6))));

    private final Map<String, Double> sectors = new LinkedHashMap<>(Map.of());

    public TablesDemo() {
        sectors.put("Agriculture", 1.6);
        sectors.put("Industrie", 17.9);
        sectors.put("Services", 80.5);
    }

    public List<Report> getRecords() {
        return records;
    }

    public List<Series> getCountries() {
        return countries;
    }

    public Map<String, Double> getSectors() {
        return sectors;
    }
}
