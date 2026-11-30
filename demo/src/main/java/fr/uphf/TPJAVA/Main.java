package fr.uphf.TPJAVA;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.logging.Logger;

import fr.uphf.TPJAVA.GestionMission.FacadeMission;
import fr.uphf.TPJAVA.GestionMission.Mission;

public class Main {
    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%5$s%n");
        Logger LOGGER = Logger.getLogger(Main.class.getName());

            
        

        
        
        /*mission.ajouterVehicule(new Rovers(1, "Rover-1", "operationel"));
        mission.ajouterVehicule(new Drones(2, "Drone-1", "operationel"));
        mission.ajouterZone(new Zone("plaine", 10));
        mission.ajouterZone(new Zone("cratère", 15));
        mission.ajouterZone(new Zone("glace", 20)); 

        
        
        LOGGER.info("Points récoltés : " + mission.getPointsRecoltes());
        
        LOGGER.info("Durabilité rover : " + mission.getListeVehiculesMission().get(0).getDurabiliteRestante());
        LOGGER.info("Planète cartographiée : " + astre.getPourcentageExplore() + "%");

        */

        // valeurs de test
        Inventaire inventaire = new Inventaire();

        Scanner sc = new Scanner(System.in);
        LOGGER.info("Chargement des données de démonstration...");
        Cadet cadetTest = new Cadet(0, "Test", "Camille", "000-000-0000", 0);
        Operateur operateurTest = new Operateur(1, "Test", "Alex", "000-000-0001", 5);
        DirecteurMission directeurTest =
                new DirecteurMission(2, "Test", "Morgan", "000-000-0002", 10, 100);
        inventaire.ajouterCadet(cadetTest);
        inventaire.ajouterOperateur(operateurTest);
        inventaire.ajouterDirecteur(directeurTest);

        Rovers roverTest = new Rovers(0, "Rover-Test", "operationel");
        Drones droneTest = new Drones(1, "Drone-Test", "operationel");
        inventaire.ajouterRovers(roverTest);
        inventaire.ajouterEngins(roverTest);
        inventaire.ajouterDrones(droneTest);
        inventaire.ajouterEngins(droneTest);

        CorpsCeleste astre = new CorpsCeleste("Astre-Test", true);
        Zone zoneTest = new Zone("plaine", 10);
        astre.ajouterZone(zoneTest);
        astre.ajouterZone(new Zone("cratere", 7));

        FacadeMission facadeMission = new FacadeMission(sc, new ArrayList<>());
        facadeMission.ajouterCorpsCeleste(astre);
        Mission mission = new Mission("Mission-Test", astre, LocalDate.now(), 50, directeurTest);
        mission.ajouterCadet(cadetTest);
        mission.ajouterOperateur(operateurTest);
        mission.ajouterVehicule(roverTest);
        mission.ajouterZone(zoneTest);
        facadeMission.ajouterMission(mission);

        int choix;
        int p = Inventaire.cadets.size() + Inventaire.operateurs.size()
                + Inventaire.directeurs.size();
        int e = Inventaire.engins.size();

        do {
            LOGGER.info("==========================================");
            LOGGER.info("       SYSTEME DE GESTION SPATIALE");
            LOGGER.info("==========================================");

            LOGGER.info("\n1. GESTION DES ELEMENTS");
            LOGGER.info("   1. Ajouter une personne");
            LOGGER.info("   2. Ajouter un engin");
            LOGGER.info("   3. Ajouter un corps celeste");
            LOGGER.info("   4. Ajouter une mission");

            LOGGER.info("\n2. GESTION DES MISSIONS");
            LOGGER.info("   5. Ouvrir le hub de gestion des missions.");

            LOGGER.info("\n3. AFFICHAGE DES LISTES");
            LOGGER.info("   9. Missions planifiees");
            LOGGER.info("   10. Missions terminees");
            LOGGER.info("   11. Engins par etat");
            LOGGER.info("   12. Operateurs disponibles");
            LOGGER.info("   13. Operateurs occupes");
            LOGGER.info("   14. Zones explorees");
            LOGGER.info("   15. Echantillons par type");

            LOGGER.info("\n4. EXPLORATION");
            LOGGER.info("   16. Afficher le taux d'exploration");

            LOGGER.info("\n0. Quitter");
            LOGGER.info("==========================================");

            LOGGER.info("Veuillez saisir votre choix : ");

            choix = sc.nextInt();

            switch (choix) {

                case 1:
                    LOGGER.info("Ajouter une personne");
                    LOGGER.info("Veux-tu ajouter un Cadet, un Operateur ou un directeur ? (1 pour Cadet, 2 pour Operateur, 3 pour Directeur)");
                    choix = sc.nextInt();

                    switch (choix) {
                        case 1:
                            LOGGER.info("Ajouter un Cadet");

                            LOGGER.info("Veuillez saisir le nom : ");
                            String nomCadet = sc.next();

                            LOGGER.info("Veuillez saisir le prénom : ");
                            String prenomCadet = sc.next();

                            LOGGER.info("Veuillez saisir le téléphone : ");
                            String telephoneCadet = sc.next();
                            
                            Cadet cadet = new Cadet(p, nomCadet, prenomCadet, telephoneCadet, 0);
                            inventaire.ajouterCadet(cadet);

                            break;
                        case 2:
                            LOGGER.info("Ajouter un Operateur");

                            LOGGER.info("Veuillez saisir le nom : ");
                            String nomOperateur = sc.next();

                            LOGGER.info("Veuillez saisir le prénom : ");
                            String prenomOperateur = sc.next();

                            LOGGER.info("Veuillez saisir le téléphone : ");
                            String telephoneOperateur = sc.next();
                            
                            Operateur operateur = new Operateur(p, nomOperateur, prenomOperateur, telephoneOperateur, 3);
                            inventaire.ajouterOperateur(operateur);
                            break;
                        case 3:
                            LOGGER.info("Ajouter un Directeur");

                            LOGGER.info("Veuillez saisir le nom : ");
                            String nomDirecteur = sc.next();

                            LOGGER.info("Veuillez saisir le prénom : ");
                            String prenomDirecteur = sc.next();

                            LOGGER.info("Veuillez saisir le téléphone : ");
                            String telephoneDirecteur = sc.next();
                            
                            DirecteurMission directeur = new DirecteurMission(p, nomDirecteur, prenomDirecteur, telephoneDirecteur, 10, 20 );
                            inventaire.ajouterDirecteur(directeur);
                            break;
                        default:
                            LOGGER.warning("Choix invalide !");
                    }
                    p++;
                    break;

                case 2:
                    LOGGER.info("Ajouter un engin");
                    
                    LOGGER.info("Veux-tu ajouter un roger ou un drone ? (1 pour roger, 2 pour drone)");
                    choix = sc.nextInt();

                    switch (choix) {
                        case 1:
                            LOGGER.info("Ajouter un roger");

                            LOGGER.info("Veuillez saisir le nom du roger : ");
                            String nomRover = sc.next();
                            
                            Rovers roger = new Rovers(e, nomRover, "operationel");
                            inventaire.ajouterRovers(roger);
                            inventaire.ajouterEngins(roger);
                            break;
                        case 2:
                            LOGGER.info("Ajouter un drone");

                            LOGGER.info("Veuillez saisir le nom du drone : ");
                            String nomDrone = sc.next();

                            Drones drone = new Drones(e, nomDrone, "operationel");
                            inventaire.ajouterDrones(drone);
                            inventaire.ajouterEngins(drone);
                            break;
                        default:
                            LOGGER.warning("Choix invalide !");
                    }
                    e++;
                    break;

                case 3:
                    LOGGER.info("Ajouter un corps celeste");

                    LOGGER.info("Veuillez saisir le nom du corps celeste : ");
                    String nomAstre = sc.next();

                    LOGGER.info("Ce corps celeste a-t-il une atmosphère ? (true/false)");
                    boolean atmosphere = sc.nextBoolean();
                    
                    astre = new CorpsCeleste(nomAstre, atmosphere);

                    LOGGER.info("Il y a t-il une zone à ajouter ? (true/false)");
                    boolean ajouterZone = sc.nextBoolean();

                    while (ajouterZone) {
                        LOGGER.info("Veuillez saisir le type de terrain de la zone : ");
                        String terrain = sc.next();

                        LOGGER.info("Veuillez saisir l'intérêt scientifique de la zone : ");
                        int interet = sc.nextInt();

                        Zone zone = new Zone(terrain, interet);
                        astre.ajouterZone(zone);

                        LOGGER.info("Il y a t-il une autre zone à ajouter ? (true/false)");
                        ajouterZone = sc.nextBoolean();
                    }
                    facadeMission.ajouterCorpsCeleste(astre);
                    break;

                case 4:
                    LOGGER.info("Ajouter une mission");

                    if (astre == null) {
                        LOGGER.warning("Aucun corps celeste n'est enregistré. Veuillez en ajouter un avant la mission.");
                        break;
                    }

                    LOGGER.info("Veuillez saisir le nom de la mission : ");
                    String nomMission = sc.next();

                    LOGGER.info("Donner l'id du diercteur : ");
                    int idDirecteur = sc.nextInt();

                    LOGGER.info("Donner le budget de la mission : ");
                    int budget = sc.nextInt();

                    DirecteurMission directeur = Inventaire.directeurs.get(idDirecteur);
                    mission = new Mission(
                        nomMission,
                        astre,
                        LocalDate.now(),
                        budget,
                        directeur
                    );

                    LOGGER.info("Veux-tu ajouter des personnes, des engins et des zones à la mission ? (true/false)");
                    boolean ajouterElements = sc.nextBoolean();

                    while (ajouterElements) {
                        LOGGER.info("Ajouter un cadet, un operateur, un engin ou une zone ? (1 pour cadet, 2 pour operateur, 3 pour engin, 4 pour zone)");
                        choix = sc.nextInt();

                        switch (choix) {
                            case 1:
                                LOGGER.info("Ajouter un cadet");
                                LOGGER.info("Donner l'id du cadet : ");
                                int idCadet = sc.nextInt();
                                Cadet cadet = Inventaire.cadets.get(idCadet);
                                mission.ajouterCadet(cadet);
                                break;
                            case 2:
                                LOGGER.info("Ajouter un operateur");
                                LOGGER.info("Donner l'id de l'operateur : ");
                                int idOperateur = sc.nextInt();
                                Operateur operateur = Inventaire.operateurs.get(idOperateur);
                                mission.ajouterOperateur(operateur);
                                break;
                            case 3:
                                LOGGER.info("Ajouter un engin");
                                LOGGER.info("Donner l'id de l'engin : ");
                                int idEngin = sc.nextInt();
                                Engins engin = Inventaire.engins.get(idEngin);
                                mission.ajouterVehicule(engin);
                                break;
                            case 4:
                                LOGGER.info("Ajouter une zone");
                                LOGGER.info("Donner l'id de la zone : ");
                                int idZone = sc.nextInt();
                                Zone zone = astre.getCarte().get(idZone);
                                mission.ajouterZone(zone);
                                break;
                            default:
                                LOGGER.warning("Choix invalide !");
                        }

                        LOGGER.info("Veux-tu ajouter d'autres éléments à la mission ? (true/false)");
                        ajouterElements = sc.nextBoolean();
                    }
                    facadeMission.ajouterMission(mission);
                    break;

                

                case 5:
                    LOGGER.info("Ouverture du hub de gestion des missions");
                    sc.nextLine();
                    facadeMission.hub();
                    break;

                case 6:
                    LOGGER.info("Cloturer automatiquement une mission");
                    break;

                case 7:
                    LOGGER.info("Afficher les missions planifiees");
                    break;

                case 8:
                    LOGGER.info("Afficher les missions terminees");
                    break;

                case 9:
                    LOGGER.info("Afficher les engins par etat");
                    
                    break;

                case 10:
                    LOGGER.info("Afficher les operateurs disponibles");
                    break;

                case 11:
                    LOGGER.info("Afficher les operateurs occupes");
                    break;

                case 12:
                    LOGGER.info("Afficher les zones explorees");
                    break;

                case 13:
                    LOGGER.info("Afficher les echantillons par type");

                    
                    break;

                case 14:
                    LOGGER.info("Afficher le taux d'exploration");
                
                    break;

                case 0:
                    LOGGER.info("Au revoir !");
                    facadeMission.close();
                    break;

                default:
                    LOGGER.warning("Choix invalide !");
            }

        } while (choix != 0);


        sc.close();
    }    
}
