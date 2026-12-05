package fr.flotte.dao;

import fr.flotte.metier.Intervention;
import fr.flotte.metier.Vehicule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InterventionDAO {

    private final Connection connexion;

    public InterventionDAO(Connection connexion) {
        this.connexion = connexion;
    }

    public List<Intervention> trouverParVehicule(String immatriculation) throws SQLException {
        List<Intervention> interventions = new ArrayList<>();
        String sql = "SELECT * FROM intervention WHERE immatriculation = ? ORDER BY id";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, immatriculation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    interventions.add(new Intervention(
                            rs.getString("date_intervention"),
                            rs.getString("type_intervention"),
                            rs.getString("description"),
                            rs.getDouble("cout"),
                            rs.getInt("kilometrage")));
                }
            }
        }
        return interventions;
    }

    // l'intervention et le nouveau kilométrage du véhicule doivent être enregistrés ensemble
    public void ajouter(Intervention intervention, Vehicule vehicule) throws SQLException {
        String sqlIntervention = "INSERT INTO intervention (immatriculation, date_intervention, type_intervention, "
                + "description, cout, kilometrage) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlVehicule = "UPDATE vehicule SET kilometrage = ? WHERE immatriculation = ?";

        connexion.setAutoCommit(false);
        try (PreparedStatement psIntervention = connexion.prepareStatement(sqlIntervention);
             PreparedStatement psVehicule = connexion.prepareStatement(sqlVehicule)) {
            psIntervention.setString(1, vehicule.getImmatriculation());
            psIntervention.setString(2, intervention.getDate());
            psIntervention.setString(3, intervention.getType());
            psIntervention.setString(4, intervention.getDescription());
            psIntervention.setDouble(5, intervention.getCout());
            psIntervention.setInt(6, intervention.getKilometrage());
            psIntervention.executeUpdate();

            psVehicule.setInt(1, intervention.getKilometrage());
            psVehicule.setString(2, vehicule.getImmatriculation());
            psVehicule.executeUpdate();

            connexion.commit();
        } catch (SQLException e) {
            connexion.rollback();
            throw e;
        } finally {
            connexion.setAutoCommit(true);
        }
    }
}
