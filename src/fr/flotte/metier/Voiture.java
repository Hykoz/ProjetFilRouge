package fr.flotte.metier;

public class Voiture extends Vehicule {

    private static final double COUT_PAR_KM = 0.15;

    private int nbPlaces;

    public Voiture(String immatriculation, String marque, String modele, int kilometrage, int nbPlaces) {
        super(immatriculation, marque, modele, kilometrage);
        setNbPlaces(nbPlaces);
    }

    public Voiture(String immatriculation, String marque, String modele, int kilometrage,
                   String etat, String collaborateur, int nbPlaces) {
        super(immatriculation, marque, modele, kilometrage, etat, collaborateur);
        setNbPlaces(nbPlaces);
    }

    private void setNbPlaces(int nbPlaces) {
        if (nbPlaces < 2 || nbPlaces > 9) {
            throw new IllegalArgumentException("Une voiture doit avoir entre 2 et 9 places.");
        }
        this.nbPlaces = nbPlaces;
    }

    public int getNbPlaces() {
        return nbPlaces;
    }

    @Override
    public double calculerCoutTrajet(double distance) {
        return distance * COUT_PAR_KM;
    }

    @Override
    public void afficherInformations() {
        System.out.println("--- Voiture ---");
        super.afficherInformations();
        System.out.println("Nombre de places : " + nbPlaces);
    }
}
