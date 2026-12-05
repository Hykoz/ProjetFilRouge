package fr.flotte.metier;

public class Utilitaire extends Vehicule {

    private static final double COUT_PAR_KM = 0.25;

    // charge maximale en kg
    private int chargeMax;

    public Utilitaire(String immatriculation, String marque, String modele, int kilometrage, int chargeMax) {
        super(immatriculation, marque, modele, kilometrage);
        setChargeMax(chargeMax);
    }

    public Utilitaire(String immatriculation, String marque, String modele, int kilometrage,
                      String etat, String collaborateur, int chargeMax) {
        super(immatriculation, marque, modele, kilometrage, etat, collaborateur);
        setChargeMax(chargeMax);
    }

    private void setChargeMax(int chargeMax) {
        if (chargeMax <= 0) {
            throw new IllegalArgumentException("La charge maximale doit être positive.");
        }
        this.chargeMax = chargeMax;
    }

    public int getChargeMax() {
        return chargeMax;
    }

    @Override
    public double calculerCoutTrajet(double distance) {
        return distance * COUT_PAR_KM;
    }

    @Override
    public void afficherInformations() {
        System.out.println("--- Utilitaire ---");
        super.afficherInformations();
        System.out.println("Charge maximale : " + chargeMax + " kg");
    }
}
