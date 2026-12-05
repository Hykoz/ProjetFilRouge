package fr.flotte.app;

import fr.flotte.dao.ConnexionBDD;
import fr.flotte.dao.InterventionDAO;
import fr.flotte.dao.VehiculeDAO;
import fr.flotte.metier.Intervention;
import fr.flotte.metier.Utilitaire;
import fr.flotte.metier.Vehicule;
import fr.flotte.metier.Voiture;
import fr.flotte.service.GestionFlotte;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== GESTION DE LA FLOTTE AUTOMOBILE ===");

        try (Connection connexion = ConnexionBDD.getConnexion()) {
            GestionFlotte flotte = new GestionFlotte(new VehiculeDAO(connexion), new InterventionDAO(connexion));
            lancerMenu(flotte);
        } catch (SQLException e) {
            System.out.println("Erreur de connexion à la base de données : " + e.getMessage());
            System.out.println("Vérifiez que MariaDB est démarré et que le script bdd/flotte.sql a été lancé.");
        }
    }

    private static void lancerMenu(GestionFlotte flotte) {
        Scanner scanner = new Scanner(System.in);
        int choix;
        do {
            afficherMenu();
            choix = lireEntier(scanner, "Votre choix : ");
            try {
                switch (choix) {
                    case 1:
                        ajouterVehicule(scanner, flotte);
                        break;
                    case 2:
                        afficherVehicules(flotte);
                        break;
                    case 3:
                        rechercherVehicule(scanner, flotte);
                        break;
                    case 4:
                        modifierVehicule(scanner, flotte);
                        break;
                    case 5:
                        supprimerVehicule(scanner, flotte);
                        break;
                    case 6:
                        changerEtat(scanner, flotte);
                        break;
                    case 7:
                        enregistrerIntervention(scanner, flotte);
                        break;
                    case 8:
                        afficherIndisponibles(flotte);
                        break;
                    case 9:
                        afficherHistorique(scanner, flotte);
                        break;
                    case 10:
                        calculerCoutTrajet(scanner, flotte);
                        break;
                    case 0:
                        System.out.println("Au revoir.");
                        break;
                    default:
                        System.out.println("Choix invalide.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Erreur base de données : " + e.getMessage());
            }
        } while (choix != 0);

        scanner.close();
    }

    private static void afficherMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. Ajouter un véhicule");
        System.out.println("2. Afficher tous les véhicules");
        System.out.println("3. Rechercher un véhicule");
        System.out.println("4. Modifier un véhicule");
        System.out.println("5. Supprimer un véhicule");
        System.out.println("6. Changer l'état d'un véhicule");
        System.out.println("7. Enregistrer une intervention");
        System.out.println("8. Afficher les véhicules indisponibles");
        System.out.println("9. Historique des interventions d'un véhicule");
        System.out.println("10. Calculer le coût d'un trajet");
        System.out.println("0. Quitter");
    }

    private static void ajouterVehicule(Scanner scanner, GestionFlotte flotte) throws SQLException {
        System.out.println("1. Voiture");
        System.out.println("2. Utilitaire");
        int type = lireEntier(scanner, "Type de véhicule : ");
        if (type != 1 && type != 2) {
            System.out.println("Type inconnu.");
            return;
        }

        String immatriculation = lireTexte(scanner, "Immatriculation (AA-123-AA) : ").toUpperCase();
        if (!Vehicule.immatriculationValide(immatriculation)) {
            System.out.println("Format d'immatriculation invalide.");
            return;
        }
        if (flotte.rechercherVehicule(immatriculation) != null) {
            System.out.println("Ce véhicule existe déjà.");
            return;
        }
        String marque = lireTexte(scanner, "Marque : ");
        String modele = lireTexte(scanner, "Modèle : ");
        int kilometrage = lireEntier(scanner, "Kilométrage : ");

        Vehicule vehicule;
        if (type == 1) {
            int nbPlaces = lireEntier(scanner, "Nombre de places : ");
            vehicule = new Voiture(immatriculation, marque, modele, kilometrage, nbPlaces);
        } else {
            int chargeMax = lireEntier(scanner, "Charge maximale (kg) : ");
            vehicule = new Utilitaire(immatriculation, marque, modele, kilometrage, chargeMax);
        }
        flotte.ajouterVehicule(vehicule);
        System.out.println("Véhicule ajouté :");
        vehicule.afficherInformations();
    }

    private static void afficherVehicules(GestionFlotte flotte) {
        if (flotte.getNombreVehicules() == 0) {
            System.out.println("Aucun véhicule enregistré.");
            return;
        }
        for (Vehicule vehicule : flotte.getVehicules()) {
            System.out.println();
            vehicule.afficherInformations();
        }
        System.out.println("\nNombre de véhicules : " + flotte.getNombreVehicules());
    }

    private static void rechercherVehicule(Scanner scanner, GestionFlotte flotte) {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule != null) {
            vehicule.afficherInformations();
            System.out.println("Nombre d'interventions : " + vehicule.getInterventions().size());
        }
    }

    private static void modifierVehicule(Scanner scanner, GestionFlotte flotte) throws SQLException {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        System.out.println("(laisser vide pour garder la valeur actuelle)");
        System.out.print("Marque (" + vehicule.getMarque() + ") : ");
        String marque = scanner.nextLine().trim();
        if (marque.isEmpty()) {
            marque = vehicule.getMarque();
        }
        System.out.print("Modèle (" + vehicule.getModele() + ") : ");
        String modele = scanner.nextLine().trim();
        if (modele.isEmpty()) {
            modele = vehicule.getModele();
        }
        flotte.modifierVehicule(vehicule, marque, modele);
        System.out.println("Véhicule modifié.");
    }

    private static void supprimerVehicule(Scanner scanner, GestionFlotte flotte) throws SQLException {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        String reponse = lireTexte(scanner, "Confirmer la suppression de " + vehicule.getImmatriculation() + " (o/n) : ");
        if (reponse.equalsIgnoreCase("o")) {
            flotte.supprimerVehicule(vehicule);
            System.out.println("Véhicule supprimé.");
        } else {
            System.out.println("Suppression annulée.");
        }
    }

    private static void changerEtat(Scanner scanner, GestionFlotte flotte) throws SQLException {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        System.out.println("État actuel : " + vehicule.getEtat());
        System.out.println("1. Départ en mission");
        System.out.println("2. Retour de mission");
        System.out.println("3. Mettre en entretien");
        System.out.println("4. Mettre hors service");
        System.out.println("5. Remettre en service");
        int choix = lireEntier(scanner, "Votre choix : ");

        switch (choix) {
            case 1:
                if (!vehicule.estDisponible()) {
                    System.out.println("Le véhicule n'est pas disponible.");
                    return;
                }
                String collaborateur = lireTexte(scanner, "Nom du collaborateur : ");
                flotte.partirEnMission(vehicule, collaborateur);
                break;
            case 2:
                int kilometrage = lireEntier(scanner, "Kilométrage au retour : ");
                flotte.rentrerDeMission(vehicule, kilometrage);
                break;
            case 3:
                flotte.mettreEnEntretien(vehicule);
                break;
            case 4:
                flotte.mettreHorsService(vehicule);
                break;
            case 5:
                flotte.remettreEnService(vehicule);
                break;
            default:
                System.out.println("Choix invalide.");
                return;
        }
        System.out.println("Nouvel état : " + vehicule.getEtat());
    }

    private static void enregistrerIntervention(Scanner scanner, GestionFlotte flotte) throws SQLException {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        if (vehicule.getEtat().equals(Vehicule.EN_MISSION)) {
            System.out.println("Le véhicule est en mission, il doit d'abord rentrer.");
            return;
        }
        String date = lireTexte(scanner, "Date (jj/mm/aaaa) : ");
        if (!Intervention.dateValide(date)) {
            System.out.println("La date doit être au format jj/mm/aaaa.");
            return;
        }
        String type = lireTexte(scanner, "Type (vidange, pneus, révision...) : ");
        System.out.print("Description : ");
        String description = scanner.nextLine().trim();
        double cout = lireDouble(scanner, "Coût (€) : ");
        int kilometrage = lireEntier(scanner, "Kilométrage du véhicule : ");

        Intervention intervention = new Intervention(date, type, description, cout, kilometrage);
        flotte.enregistrerIntervention(vehicule, intervention);
        System.out.println("Intervention enregistrée.");
    }

    private static void afficherIndisponibles(GestionFlotte flotte) {
        List<Vehicule> indisponibles = flotte.getVehiculesIndisponibles();
        if (indisponibles.isEmpty()) {
            System.out.println("Tous les véhicules sont disponibles.");
            return;
        }
        for (Vehicule vehicule : indisponibles) {
            System.out.print(vehicule.getImmatriculation() + " - " + vehicule.getMarque() + " "
                    + vehicule.getModele() + " : " + vehicule.getEtat());
            if (vehicule.getEtat().equals(Vehicule.EN_MISSION)) {
                System.out.print(" (" + vehicule.getCollaborateur() + ")");
            }
            System.out.println();
        }
        System.out.println(indisponibles.size() + " véhicule(s) indisponible(s).");
    }

    private static void afficherHistorique(Scanner scanner, GestionFlotte flotte) {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        if (vehicule.getInterventions().isEmpty()) {
            System.out.println("Aucune intervention pour ce véhicule.");
            return;
        }
        System.out.println("Historique de " + vehicule.getImmatriculation() + " :");
        for (Intervention intervention : vehicule.getInterventions()) {
            intervention.afficher();
        }
        System.out.printf("Coût total de l'entretien : %.2f €%n", vehicule.calculerCoutEntretien());
    }

    private static void calculerCoutTrajet(Scanner scanner, GestionFlotte flotte) {
        Vehicule vehicule = choisirVehicule(scanner, flotte);
        if (vehicule == null) {
            return;
        }
        double distance = lireDouble(scanner, "Distance du trajet (km) : ");
        if (distance <= 0) {
            System.out.println("La distance doit être positive.");
            return;
        }
        afficherCoutTrajet(vehicule, distance);
    }

    private static void afficherCoutTrajet(Vehicule vehicule, double distance) {
        double cout = vehicule.calculerCoutTrajet(distance);
        System.out.printf("Coût estimé pour %.1f km : %.2f €%n", distance, cout);
    }

    private static Vehicule choisirVehicule(Scanner scanner, GestionFlotte flotte) {
        String immatriculation = lireTexte(scanner, "Immatriculation : ");
        Vehicule vehicule = flotte.rechercherVehicule(immatriculation);
        if (vehicule == null) {
            System.out.println("Aucun véhicule trouvé avec l'immatriculation " + immatriculation.toUpperCase() + ".");
        }
        return vehicule;
    }

    private static int lireEntier(Scanner scanner, String message) {
        System.out.print(message);
        while (!scanner.hasNextInt()) {
            System.out.println("Veuillez saisir un nombre entier.");
            scanner.nextLine();
            System.out.print(message);
        }
        int valeur = scanner.nextInt();
        scanner.nextLine();
        return valeur;
    }

    private static double lireDouble(Scanner scanner, String message) {
        System.out.print(message);
        while (!scanner.hasNextDouble()) {
            System.out.println("Veuillez saisir un nombre.");
            scanner.nextLine();
            System.out.print(message);
        }
        double valeur = scanner.nextDouble();
        scanner.nextLine();
        return valeur;
    }

    private static String lireTexte(Scanner scanner, String message) {
        String texte;
        do {
            System.out.print(message);
            texte = scanner.nextLine().trim();
            if (texte.isEmpty()) {
                System.out.println("Ce champ est obligatoire.");
            }
        } while (texte.isEmpty());
        return texte;
    }
}
