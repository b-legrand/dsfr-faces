package fr.gouv.dsfr.showcase;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Backing bean of richfaces/saisie-avancee.xhtml (phase 3, third batch). */
@Named
@ViewScoped
public class AdvancedDemo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String html = "<p>Bonjour <strong>DSFR</strong></p>";
    private String name;
    private String email;
    private String color = "bleu";
    private List<Commune> chosen = new ArrayList<>(List.of(new CommuneConverter().getAsObject(null, null, "Brest")));
    private List<Commune> team = new ArrayList<>();
    private List<String> cities = new ArrayList<>(List.of("Nantes", "Rennes", "Brest", "Quimper"));
    private List<Commune> ranking = new ArrayList<>(new Communes().getAll().subList(0, 4));
    private String summary;
    private int changes;

    public void apply() {
        summary = "Choisies : " + chosen.stream().map(Commune::getName).collect(Collectors.joining(", "))
                + " ; ordre : " + String.join(", ", cities)
                + " ; classement : " + ranking.stream().map(Commune::getName).collect(Collectors.joining(", "))
                + " ; nom : " + name + " ; couleur : " + color;
    }

    /** f:ajax listener of the pick list. */
    public void chosenChanged() {
        changes++;
    }

    public int getChanges() {
        return changes;
    }

    public String getHtml() {
        return html;
    }

    public void setHtml(String html) {
        this.html = html;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public List<Commune> getChosen() {
        return chosen;
    }

    public void setChosen(List<Commune> chosen) {
        this.chosen = chosen;
    }

    public List<Commune> getTeam() {
        return team;
    }

    public void setTeam(List<Commune> team) {
        this.team = team;
    }

    public List<String> getCities() {
        return cities;
    }

    public void setCities(List<String> cities) {
        this.cities = cities;
    }

    public List<Commune> getRanking() {
        return ranking;
    }

    public void setRanking(List<Commune> ranking) {
        this.ranking = ranking;
    }

    public String getSummary() {
        return summary;
    }
}
