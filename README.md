# Gestion d'une flotte automobile

Projet fil rouge du module Java en BTS SIO.

Application console en Java pour gérer les véhicules d'une entreprise : savoir lesquels sont disponibles, qui les utilise, et suivre leurs entretiens. Les données sont stockées dans une base MariaDB.

## Fonctionnalités

- ajouter, afficher, rechercher et supprimer un véhicule (voiture ou utilitaire)
- modifier la marque et le modèle d'un véhicule
- changer l'état d'un véhicule (en mission, disponible, en entretien, hors service)
- enregistrer une intervention (vidange, pneus, révision...)
- afficher les véhicules indisponibles
- voir l'historique des interventions d'un véhicule et le coût total
- calculer le coût d'un trajet : 0,15 €/km pour une voiture et 0,25 €/km pour un utilitaire

## Lancer le projet

Il faut Java 21 et MariaDB lancé.

Créer la base avec le script (il crée aussi l'utilisateur utilisé par l'application) :

```
mysql -u root -p < bdd/flotte.sql
```

Attention, relancer le script écrase la base et remet les données de départ.

Compiler puis lancer (testé sur Mac) :

```
javac -d out src/fr/flotte/*/*.java
java -cp "out:lib/*" fr.flotte.app.Main
```

Le driver JDBC de MariaDB est dans le dossier `lib`. La connexion à la base se règle dans `ConnexionBDD.java`.

Avec IntelliJ : ajouter le jar du dossier `lib` dans les librairies du projet (Project Structure > Modules > Dependencies), puis lancer `Main`.

## Organisation

- `app` : la classe Main avec le menu
- `metier` : Vehicule (classe abstraite), Voiture, Utilitaire et Intervention
- `service` : GestionFlotte, qui garde les véhicules en mémoire et fait le lien avec la base
- `dao` : ConnexionBDD, VehiculeDAO et InterventionDAO pour les requêtes SQL

## Règles métier

- l'immatriculation doit être au format AA-123-AA et ne peut pas exister deux fois
- le kilométrage ne peut pas baisser
- une voiture a entre 2 et 9 places
- un véhicule ne peut partir en mission que s'il est disponible
- un véhicule en mission ne peut pas recevoir d'intervention ni être supprimé
- une intervention met à jour le kilométrage du véhicule
- quand on supprime un véhicule, ses interventions sont supprimées aussi

## Tests

Les tests sont faits en partant de la base de départ (script SQL relancé).

| Test | Saisie | Résultat attendu | Résultat obtenu |
|---|---|---|---|
| Mauvais choix dans le menu | 15 | message d'erreur | Choix invalide |
| Lettres au lieu d'un nombre | abc | on redemande la saisie | le programme redemande le choix |
| Immatriculation mauvais format | 12-ABC-34 | refusé | refusé |
| Immatriculation déjà prise | FG-482-KT | refusé | refusé, le véhicule existe déjà |
| Ajout d'une voiture | KP-530-VD, Toyota Yaris, 12000 km, 5 places | ajoutée | ajoutée et affichée |
| Recherche d'un véhicule | FG-482-KT | fiche du véhicule | fiche de la Renault Clio |
| Recherche d'un véhicule qui n'existe pas | ZZ-999-ZZ | message | aucun véhicule trouvé |
| Modification | HC-261-PL, marque laissée vide, modèle Trafic | modèle changé | Renault Trafic |
| Véhicules indisponibles | menu 8 | les 3 véhicules pas disponibles | DW-718-NS, EZ-935-BH, GM-107-RA |
| Départ en mission | FG-482-KT, Julie Moreau | passe en mission | En mission |
| Retour avec un kilométrage plus petit | GM-107-RA, 70000 km | refusé | refusé (minimum 78900 km) |
| Intervention | HC-261-PL, vidange du 05/12/2026, 95,50 €, 98400 km | enregistrée | enregistrée, visible dans l'historique |
| Intervention sur un véhicule en mission | GM-107-RA | refusé | refusé |
| Date mal écrite | 32/13/2026 | refusé | refusé |
| Coût d'un trajet de 120 km | FG-482-KT puis HC-261-PL | 18 € et 30 € | 18,00 € et 30,00 € |
| Suppression d'un véhicule en mission | GM-107-RA | refusé | refusé |
| Suppression | DW-718-NS, confirmation o | supprimé | supprimé avec ses interventions |
| Affichage après l'ajout, la modif et la suppression | menu 2 | liste à jour | 5 véhicules, avec la Yaris et le Trafic, sans la Sandero |
| Quitter | 0 | le programme s'arrête | Au revoir |

Pour les nombres à virgule (prix, distance), il faut taper une virgule (95,50) sur un PC en français, sinon la saisie est refusée.
