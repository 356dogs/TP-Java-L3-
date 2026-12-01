package fr.uphf.TPJAVA;

import java.util.Optional;
import java.util.Scanner;
import java.util.logging.Logger;

public abstract class Engins {
    private int id;
    private static final Logger LOGGER = Logger.getLogger(Engins.class.getName());

    private String nom;
    private String etat;
    private int durabilite = 6;

    public Engins(int id, String nom, String etat) {
        this.id = id;
        this.nom = nom;
        this.etat = "operationel";
    }

    public abstract Optional<Echantillon> explorerZone(Zone zone);

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getID()
    {return this.id;}

    public int getDurabiliteResante() {
        return durabilite;
    }

    public int getDurabiliteRestante() {
        return durabilite;
    }


    public static void ajoutEngin(Inventaire inventaire, int e, Scanner sc) {
        int choix;
        LOGGER.info("Veux-tu ajouter un roger ou un drone ? (1 pour roger, 2 pour drone)");
        choix = sc.nextInt();

            switch (choix) {
                case 1:
                    LOGGER.info("Ajouter un roger");

                    LOGGER.info("Veuillez saisir le nom du roger : ");
                    String nomRover = sc.next();
                            
                    Rovers roger = new Rovers(e, nomRover, "operationel");
                    inventaire.ajouterEngins(roger);
                    break;
                case 2:
                    LOGGER.info("Ajouter un drone");

                    LOGGER.info("Veuillez saisir le nom du drone : ");
                    String nomDrone = sc.next();

                    Drones drone = new Drones(e, nomDrone, "operationel");
                    inventaire.ajouterEngins(drone);
                    break;
                default:
                     LOGGER.warning("Choix invalide !");
        }
    }

    public void perdreDurabilite() {
        if (durabilite > 0) {
            durabilite--;
            if (durabilite == 0) {
                this.etat = "en panne";
            }
        } else {
            this.etat = "en panne";
        }
    }

    public boolean estOperationel() {
        return durabilite > 0 && "operationel".equalsIgnoreCase(etat);
    }
}
