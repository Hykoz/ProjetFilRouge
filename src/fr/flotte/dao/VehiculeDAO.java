package fr.flotte.dao;

import fr.flotte.metier.Utilitaire;
import fr.flotte.metier.Vehicule;
import fr.flotte.metier.Voiture;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculeDAO {

    private final Connection connexion;

    public VehiculeDAO(Connection connexion) {
        this.connexion = connexion;
    }

    public List<Vehicule> trouverTous() throws SQLException {
        List<Vehicule> vehicules = new ArrayList<>();
        String sql = "SELECT * FROM vehicule";
        try (PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String immatriculation = rs.getString("immatriculation");
                String marque = rs.getString("marque");
                String modele = rs.getString("modele");
                int kilometrage = rs.getInt("kilometrage");
                String etat = rs.getString("etat");
                String collaborateur = rs.getString("collaborateur");

                if (rs.getString("type").equals("Voiture")) {
                    vehicules.add(new Voiture(immatriculation, marque, modele, kilometrage,
                            etat, collaborateur, rs.getInt("nb_places")));
                } else {
                    vehicules.add(new Utilitaire(immatriculation, marque, modele, kilometrage,
                            etat, collaborateur, rs.getInt("charge_max")));
                }
            }
        }
        return vehicules;
    }

    public void ajouter(Vehicule vehicule) throws SQLException {
        String sql = "INSERT INTO vehicule (immatriculation, type, marque, modele, kilometrage, etat, nb_places, charge_max) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, vehicule.getImmatriculation());
            ps.setString(3, vehicule.getMarque());
            ps.setString(4, vehicule.getModele());
            ps.setInt(5, vehicule.getKilometrage());
            ps.setString(6, vehicule.getEtat());
            if (vehicule instanceof Voiture) {
                Voiture voiture = (Voiture) vehicule;
                ps.setString(2, "Voiture");
                ps.setInt(7, voiture.getNbPlaces());
                ps.setNull(8, Types.INTEGER);
            } else {
                Utilitaire utilitaire = (Utilitaire) vehicule;
                ps.setString(2, "Utilitaire");
                ps.setNull(7, Types.INTEGER);
                ps.setInt(8, utilitaire.getChargeMax());
            }
            ps.executeUpdate();
        }
    }

    public void modifier(Vehicule vehicule) throws SQLException {
        String sql = "UPDATE vehicule SET marque = ?, modele = ?, kilometrage = ?, etat = ?, collaborateur = ? "
                + "WHERE immatriculation = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, vehicule.getMarque());
            ps.setString(2, vehicule.getModele());
            ps.setInt(3, vehicule.getKilometrage());
            ps.setString(4, vehicule.getEtat());
            ps.setString(5, vehicule.getCollaborateur());
            ps.setString(6, vehicule.getImmatriculation());
            ps.executeUpdate();
        }
    }

    public void supprimer(String immatriculation) throws SQLException {
        String sql = "DELETE FROM vehicule WHERE immatriculation = ?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            ps.executeUpdate();
        }
    }
}
