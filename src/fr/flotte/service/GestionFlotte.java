package fr.flotte.service;

import fr.flotte.dao.InterventionDAO;
import fr.flotte.dao.VehiculeDAO;
import fr.flotte.metier.Intervention;
import fr.flotte.metier.Vehicule;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GestionFlotte {

    // clé = immatriculation, TreeMap pour avoir les véhicules triés à l'affichage
    private Map<String, Vehicule> vehicules;
    private VehiculeDAO vehiculeDAO;
    private InterventionDAO interventionDAO;

    public GestionFlotte(VehiculeDAO vehiculeDAO, InterventionDAO interventionDAO) throws SQLException {
        this.vehicules = new TreeMap<>();
        this.vehiculeDAO = vehiculeDAO;
        this.interventionDAO = interventionDAO;
        chargerDonnees();
    }

    // au démarrage on recrée les objets à partir de la base
    private void chargerDonnees() throws SQLException {
        for (Vehicule vehicule : vehiculeDAO.trouverTous()) {
            for (Intervention intervention : interventionDAO.trouverParVehicule(vehicule.getImmatriculation())) {
                vehicule.getInterventions().add(intervention);
            }
            vehicules.put(vehicule.getImmatriculation(), vehicule);
        }
    }

    public void ajouterVehicule(Vehicule vehicule) throws SQLException {
        if (vehicules.containsKey(vehicule.getImmatriculation())) {
            throw new IllegalArgumentException("Un véhicule avec cette immatriculation existe déjà.");
        }
        vehiculeDAO.ajouter(vehicule);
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

    public void modifierVehicule(Vehicule vehicule, String marque, String modele) throws SQLException {
        vehicule.modifier(marque, modele);
        vehiculeDAO.modifier(vehicule);
    }

    public void supprimerVehicule(Vehicule vehicule) throws SQLException {
        if (vehicule.getEtat().equals(Vehicule.EN_MISSION)) {
            throw new IllegalArgumentException("Impossible de supprimer un véhicule en mission.");
        }
        vehiculeDAO.supprimer(vehicule.getImmatriculation());
        vehicules.remove(vehicule.getImmatriculation());
    }

    public void partirEnMission(Vehicule vehicule, String collaborateur) throws SQLException {
        vehicule.partirEnMission(collaborateur);
        vehiculeDAO.modifier(vehicule);
    }

    public void rentrerDeMission(Vehicule vehicule, int kilometrage) throws SQLException {
        vehicule.rentrerDeMission(kilometrage);
        vehiculeDAO.modifier(vehicule);
    }

    public void mettreEnEntretien(Vehicule vehicule) throws SQLException {
        vehicule.mettreEnEntretien();
        vehiculeDAO.modifier(vehicule);
    }

    public void mettreHorsService(Vehicule vehicule) throws SQLException {
        vehicule.mettreHorsService();
        vehiculeDAO.modifier(vehicule);
    }

    public void remettreEnService(Vehicule vehicule) throws SQLException {
        vehicule.remettreEnService();
        vehiculeDAO.modifier(vehicule);
    }

    public void enregistrerIntervention(Vehicule vehicule, Intervention intervention) throws SQLException {
        vehicule.ajouterIntervention(intervention);
        interventionDAO.ajouter(intervention, vehicule);
    }

    public int getNombreVehicules() {
        return vehicules.size();
    }
}
