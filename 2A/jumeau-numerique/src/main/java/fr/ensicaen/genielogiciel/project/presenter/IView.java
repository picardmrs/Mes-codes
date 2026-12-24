package fr.ensicaen.genielogiciel.project.presenter;

import java.util.List;

/** Demandes du Presenter à la View : première rubrique de suivi.md. */
public interface IView {
   
    void displayMachines(List<String> machineIds);

   
    void displayMachineState(String machineId, String state);

    /** Afficher le contenu du stock de la machine : vide, lot à usiner ou lot usiné. */
    void displayMachineStock(String machineId, MachineStockState state);

    /** Afficher ou non le lot en cours d'usinage dans la machine. */
    void displayMachiningPiece(String machineId, boolean visible);

    /** Afficher le stock de pièces brutes (infini) devant la machine. */
    void displayRawStock(String machineId);

    /** Afficher le nombre de pièces du stock de produits finis. */
    void displayFinishedStock(String machineId, long count);

    
    void displayMachineEngagement(String machineId, double engagementRate);

    
    void displayElapsedTime(double elapsedMinutes, double durationMinutes);

   
    void displaySimulationCommands();

    /** Afficher le catalogue des machines disponibles pour les ajouter à la ligne. */
    void displayMachineCatalog(List<String> catalogIds);

    /** Afficher la disposition et l’ordre des machines dans la ligne. */
    void displayMachineLayout(List<String> orderedMachineIds);

    
    void displayParameters(double durationMinutes, String robotRuleId, double speed);

    /** Afficher les règles de gestion des appels du robot disponibles (R1 à R5). */
    void displayRobotRules(List<String> ruleIds);

   
    void displayRobot(double position, String state);

    /** Afficher le bras du robot : son orientation et s'il tient un lot. */
    void displayRobotArm(RobotArmTarget target, boolean holdingPiece);

    
    void displayRobotEngagement(double rate);

    
    void displayTotalFinishedPieces(long count);

    
    void displayFinalResults(String results);

    /** Afficher les commandes de mise en panne et de remise en marche de chaque machine. */
    void displayMachineFailureCommands(String machineId);

    /** Afficher la commande de reprise de la simulation. */
    void displayResumeCommand();

    /** Afficher les messages d’erreur et de confirmation. */
    void displayMessage(String message, boolean error);

    /** Activer ou désactiver les commandes selon les indications du presenter. */
    void setCommandEnabled(String commandId, boolean enabled);

    /** Afficher les textes de l’interface dans la langue choisie (français ou anglais). */
    void displayLanguage(String languageTag);

    /** Afficher les paramètres restaurés après le chargement d’une configuration. */
    void displayLoadedParameters(double durationMinutes, String robotRuleId, double speed, List<String> orderedMachineIds);

}
