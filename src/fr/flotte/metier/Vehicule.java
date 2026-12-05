package fr.flotte.metier;

import java.util.ArrayList;
import java.util.List;

public abstract class Vehicule {

    public static final String DISPONIBLE = "Disponible";
    public static final String EN_MISSION = "En mission";
    public static final String EN_ENTRETIEN = "En entretien";
    public static final String HORS_SERVICE = "Hors service";

    private String immatriculation;
    private String marque;
    private String modele;
    private int kilometrage;
    private String etat;
    private String collaborateur;
    private List<Intervention> interventions;

    public Vehicule(String immatriculation, String marque, String modele, int kilometrage) {
        if (!immatriculationValide(immatriculation)) {
            throw new IllegalArgumentException("L'immatriculation doit être au format AA-123-AA.");
        }
        if (marque == null || marque.trim().isEmpty() || modele == null || modele.trim().isEmpty()) {
            throw new IllegalArgumentException("La marque et le modèle sont obligatoires.");
        }
        if (kilometrage < 0) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas être négatif.");
        }
        this.immatriculation = immatriculation.toUpperCase();
        this.marque = marque.trim();
        this.modele = modele.trim();
        this.kilometrage = kilometrage;
        this.etat = DISPONIBLE;
        this.collaborateur = null;
        this.interventions = new ArrayList<>();
    }

    // 2 lettres, tiret, 3 chiffres, tiret, 2 lettres
    public static boolean immatriculationValide(String immatriculation) {
        if (immatriculation == null || immatriculation.length() != 9) {
            return false;
        }
        String immat = immatriculation.toUpperCase();
        for (int i = 0; i < immat.length(); i++) {
            char c = immat.charAt(i);
            if (i == 2 || i == 6) {
                if (c != '-') {
                    return false;
                }
            } else if (i >= 3 && i <= 5) {
                if (c < '0' || c > '9') {
                    return false;
                }
            } else if (c < 'A' || c > 'Z') {
                return false;
            }
        }
        return true;
    }

    public abstract double calculerCoutTrajet(double distance);

    public void modifier(String marque, String modele) {
        if (marque == null || marque.trim().isEmpty() || modele == null || modele.trim().isEmpty()) {
            throw new IllegalArgumentException("La marque et le modèle sont obligatoires.");
        }
        this.marque = marque.trim();
        this.modele = modele.trim();
    }

    public boolean estDisponible() {
        return etat.equals(DISPONIBLE);
    }

    public void partirEnMission(String collaborateur) {
        if (!estDisponible()) {
            throw new IllegalArgumentException("Le véhicule n'est pas disponible (" + etat + ").");
        }
        if (collaborateur == null || collaborateur.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du collaborateur est obligatoire.");
        }
        this.collaborateur = collaborateur.trim();
        this.etat = EN_MISSION;
    }

    public void rentrerDeMission(int nouveauKilometrage) {
        if (!etat.equals(EN_MISSION)) {
            throw new IllegalArgumentException("Le véhicule n'est pas en mission.");
        }
        if (nouveauKilometrage < kilometrage) {
            throw new IllegalArgumentException("Le kilométrage ne peut pas être inférieur à " + kilometrage + " km.");
        }
        this.kilometrage = nouveauKilometrage;
        this.collaborateur = null;
        this.etat = DISPONIBLE;
    }

    public void mettreEnEntretien() {
        if (etat.equals(EN_MISSION)) {
            throw new IllegalArgumentException("Le véhicule doit d'abord rentrer de mission.");
        }
        this.etat = EN_ENTRETIEN;
    }

    public void mettreHorsService() {
        if (etat.equals(EN_MISSION)) {
            throw new IllegalArgumentException("Le véhicule doit d'abord rentrer de mission.");
        }
        this.etat = HORS_SERVICE;
    }

    public void remettreEnService() {
        if (estDisponible() || etat.equals(EN_MISSION)) {
            throw new IllegalArgumentException("Le véhicule n'est ni en entretien ni hors service.");
        }
        this.etat = DISPONIBLE;
    }

    public void ajouterIntervention(Intervention intervention) {
        if (etat.equals(EN_MISSION)) {
            throw new IllegalArgumentException("Impossible : le véhicule est en mission.");
        }
        if (intervention.getKilometrage() < kilometrage) {
            throw new IllegalArgumentException("Le kilométrage de l'intervention ne peut pas être inférieur à " + kilometrage + " km.");
        }
        interventions.add(intervention);
        this.kilometrage = intervention.getKilometrage();
    }

    public double calculerCoutEntretien() {
        double total = 0;
        for (Intervention intervention : interventions) {
            total += intervention.getCout();
        }
        return total;
    }

    public void afficherInformations() {
        System.out.println("Immatriculation : " + immatriculation);
        System.out.println("Marque / modèle : " + marque + " " + modele);
        System.out.println("Kilométrage : " + kilometrage + " km");
        System.out.print("État : " + etat);
        if (etat.equals(EN_MISSION)) {
            System.out.print(" (" + collaborateur + ")");
        }
        System.out.println();
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public int getKilometrage() {
        return kilometrage;
    }

    public String getEtat() {
        return etat;
    }

    public String getCollaborateur() {
        return collaborateur;
    }

    public List<Intervention> getInterventions() {
        return interventions;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Vehicule autre = (Vehicule) obj;
        return immatriculation.equals(autre.immatriculation);
    }

    @Override
    public int hashCode() {
        return immatriculation.hashCode();
    }
}
