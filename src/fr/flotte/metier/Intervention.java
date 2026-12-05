package fr.flotte.metier;

public class Intervention {

    private String date;
    private String type;
    private String description;
    private double cout;
    private int kilometrage;

    public Intervention(String date, String type, String description, double cout, int kilometrage) {
        if (!dateValide(date)) {
            throw new IllegalArgumentException("La date doit être au format jj/mm/aaaa.");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Le type d'intervention est obligatoire.");
        }
        if (cout < 0) {
            throw new IllegalArgumentException("Le coût ne peut pas être négatif.");
        }
        if (kilometrage < 0) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas être négatif.");
        }
        this.date = date;
        this.type = type.trim();
        this.description = description;
        this.cout = cout;
        this.kilometrage = kilometrage;
    }

    private static boolean dateValide(String date) {
        if (date == null || date.length() != 10) {
            return false;
        }
        return date.charAt(2) == '/' && date.charAt(5) == '/';
    }

    public void afficher() {
        System.out.printf("%s | %-20s | %8d km | %8.2f € | %s%n", date, type, kilometrage, cout, description);
    }

    public String getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public double getCout() {
        return cout;
    }

    public int getKilometrage() {
        return kilometrage;
    }
}
