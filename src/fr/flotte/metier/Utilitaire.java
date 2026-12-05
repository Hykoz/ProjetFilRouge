package fr.flotte.metier;

public class Utilitaire extends Vehicule {

    private static final double COUT_PAR_KM = 0.25;

    private int chargeMax; // en kg

    public Utilitaire(String immatriculation, String marque, String modele, int kilometrage, int chargeMax) {
        super(immatriculation, marque, modele, kilometrage);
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
