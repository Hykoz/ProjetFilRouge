package fr.flotte.service;

import fr.flotte.metier.Intervention;
import fr.flotte.metier.Vehicule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GestionFlotte {

    // cle = immatriculation, TreeMap pour avoir les vehicules tries a l'affichage
    private Map<String, Vehicule> vehicules;

    public GestionFlotte() {
        this.vehicules = new TreeMap<>();
    }

    public void ajouterVehicule(Vehicule vehicule) {
        if (vehicules.containsKey(vehicule.getImmatriculation())) {
            throw new IllegalArgumentException("Un véhicule avec cette immatriculation existe déjà.");
        }
        vehicules.put(vehicule.getImmatriculation(), vehicule);
    }

    public Vehicule rechercherVehicule(String immatriculation) {
        return vehicules.get(immatriculation.trim().toUpperCase());
    }

    public Collection<Vehicule> getVehicules() {
        return vehicules.values();
    }

    public List<Vehicule> getVehiculesIndisponibles() {
        List<Vehicule> indisponibles = new ArrayList<>();
        for (Vehicule vehicule : vehicules.values()) {
            if (!vehicule.estDisponible()) {
                indisponibles.add(vehicule);
            }
        }
        return indisponibles;
    }

    public void modifierVehicule(Vehicule vehicule, String marque, String modele) {
        vehicule.modifier(marque, modele);
    }

    public void supprimerVehicule(Vehicule vehicule) {
        if (vehicule.getEtat().equals(Vehicule.EN_MISSION)) {
            throw new IllegalArgumentException("Impossible de supprimer un véhicule en mission.");
        }
        vehicules.remove(vehicule.getImmatriculation());
    }

    public void partirEnMission(Vehicule vehicule, String collaborateur) {
        vehicule.partirEnMission(collaborateur);
    }

    public void rentrerDeMission(Vehicule vehicule, int kilometrage) {
        vehicule.rentrerDeMission(kilometrage);
    }

    public void mettreEnEntretien(Vehicule vehicule) {
        vehicule.mettreEnEntretien();
    }

    public void mettreHorsService(Vehicule vehicule) {
        vehicule.mettreHorsService();
    }

    public void remettreEnService(Vehicule vehicule) {
        vehicule.remettreEnService();
    }

    public void enregistrerIntervention(Vehicule vehicule, Intervention intervention) {
        vehicule.ajouterIntervention(intervention);
    }

    public int getNombreVehicules() {
        return vehicules.size();
    }
}
