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

    public static boolean dateValide(String date) {
        if (date == null || date.length() != 10) {
            return false;
        }
        if (date.charAt(2) != '/' || date.charAt(5) != '/') {
            return false;
        }
        try {
            int jour = Integer.parseInt(date.substring(0, 2));
            int mois = Integer.parseInt(date.substring(3, 5));
            Integer.parseInt(date.substring(6));
            return jour >= 1 && jour <= 31 && mois >= 1 && mois <= 12;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void afficher() {
        System.out.println(date + " - " + type + " - " + kilometrage + " km - " + cout + " €");
        if (description != null && !description.isEmpty()) {
            System.out.println("   " + description);
        }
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
