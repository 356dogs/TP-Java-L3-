package fr.uphf.TPJAVA;

import java.util.Scanner;
import java.util.logging.Logger;

public abstract class Personne {
    
    private static final Logger LOGGER = Logger.getLogger(Personne.class.getName());

    private int id;
    private String nom;
    private String prenom;
    private String telephone;

    public Personne(int id, String nom, String prenom, String telephone) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }

    // Getters et setters
    public int getId() {return id;}

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public static void ajoutPersonne(Inventaire inventaire, int c, int o, int d, Scanner sc) {
        int choix;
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
                            
                Cadet cadet = new Cadet(c, nomCadet, prenomCadet, telephoneCadet, 0);
                inventaire.ajouterCadet(cadet);

                c++;

                break;
            case 2:
                LOGGER.info("Ajouter un Operateur");

                LOGGER.info("Veuillez saisir le nom : ");
                String nomOperateur = sc.next();

                LOGGER.info("Veuillez saisir le prénom : ");
                String prenomOperateur = sc.next();

                LOGGER.info("Veuillez saisir le téléphone : ");
                String telephoneOperateur = sc.next();
                            
                Operateur operateur = new Operateur(o, nomOperateur, prenomOperateur, telephoneOperateur, 3);
                inventaire.ajouterOperateur(operateur);
                o++;
                break;
            case 3:
                LOGGER.info("Ajouter un Directeur");

                LOGGER.info("Veuillez saisir le nom : ");
                String nomDirecteur = sc.next();

                LOGGER.info("Veuillez saisir le prénom : ");
                String prenomDirecteur = sc.next();

                LOGGER.info("Veuillez saisir le téléphone : ");
                String telephoneDirecteur = sc.next();
                            
                DirecteurMission directeur = new DirecteurMission(d, nomDirecteur, prenomDirecteur, telephoneDirecteur, 10, 20 );
                inventaire.ajouterDirecteur(directeur);
                d++;
                break;
            default:
                LOGGER.warning("Choix invalide !");
        }
                
    }
}
