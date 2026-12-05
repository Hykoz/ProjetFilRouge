package fr.flotte.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnexionBDD {

    private static final String URL = "jdbc:mariadb://localhost:3306/flotte";
    private static final String UTILISATEUR = "flotte_app";
    private static final String MOT_DE_PASSE = "flotte2026";

    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
