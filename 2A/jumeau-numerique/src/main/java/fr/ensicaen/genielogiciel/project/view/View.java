package fr.ensicaen.genielogiciel.project.view;

import fr.ensicaen.genielogiciel.project.presenter.IView;
import fr.ensicaen.genielogiciel.project.presenter.Presenter;
import javafx.application.Platform;

import java.util.Objects;

/**
 * Base des vues : reçoit les événements de l'utilisateur et transmet ses intentions au Presenter.
 * Les demandes d'affichage de IView sont implémentées par les vues concrètes (ex. MainView).
 */
public abstract class View implements IView {
    /**
     * Durée réelle d'un pas de simulation (une minute simulée à la vitesse 1).
     * Un lot dure 10 minutes, soit 5 s : assez pour voir les 7 gestes du robot (voir SimulationPane).
     */
    private static final long TICK_INTERVAL_MILLIS = 500;

    private Presenter presenter;

    public void setPresenter( Presenter presenter ) {
        this.presenter = Objects.requireNonNull(presenter);
    }

    /** Événement utilisateur : choisir la durée de la simulation, en minutes. */
    public void onChooseDuration( String enteredMinutes ) {
        presenter.setSimulationDuration(enteredMinutes);
    }

    /** Événement utilisateur : choisir la règle de gestion des appels du robot (R1 à R5). */
    public void onChooseRobotRule( String ruleId ) {
        presenter.setRobotRule(ruleId);
    }

    /** Événement utilisateur : ajouter une machine du catalogue à la ligne. */
    public void onAddMachine( String catalogId ) {
        presenter.addMachine(catalogId);
    }

    /** Événement utilisateur : retirer une machine de la ligne. */
    public void onRemoveMachine( String machineId ) {
        presenter.removeMachine(machineId);
    }

    /** Événement utilisateur : réorganiser les machines dans la ligne par glisser-déposer. */
    public void onMoveMachine( String machineId, int targetIndex ) {
        presenter.moveMachine(machineId, targetIndex);
    }

    /**
     * Événement utilisateur : lancer la simulation.
     * Le Presenter fait avancer la simulation sur un thread de travail ; Platform::runLater
     * ramène chaque pas sur le thread JavaFX, le seul autorisé à modifier l'affichage.
     */
    public void onStartSimulation() {
        presenter.launchSimulation(TICK_INTERVAL_MILLIS, Platform::runLater);
    }

    /** Événement utilisateur : arrêter la simulation. */
    public void onStopSimulation() {
        presenter.stopSimulation();
    }

    /** Événement utilisateur : mettre la simulation en pause. */
    public void onPauseSimulation() {
        presenter.pauseSimulation();
    }

    /** Événement utilisateur : reprendre la simulation après une pause. */
    public void onResumeSimulation() {
        presenter.resumeSimulation();
    }

    /** Événement utilisateur : changer la vitesse de la simulation (multiplicateur). */
    public void onChangeSpeed( String enteredMultiplier ) {
        presenter.setSimulationSpeed(enteredMultiplier);
    }

    /** Événement utilisateur : mettre une machine en panne. */
    public void onBreakMachine( String machineId ) {
        presenter.breakMachine(machineId);
    }

    /** Événement utilisateur : remettre en marche une machine en panne. */
    public void onRestartMachine( String machineId ) {
        presenter.repairMachine(machineId);
    }

    /** Événement utilisateur : choisir la langue de l'interface (français ou anglais). */
    public void onChooseLanguage( String languageTag ) {
        presenter.setLanguage(languageTag);
    }

    /** Événement utilisateur : demander la sauvegarde des paramètres de la configuration. */
    public void onSaveConfiguration( String path ) {
        presenter.saveConfiguration(path);
    }

    /** Événement utilisateur : demander le chargement des paramètres d'une configuration. */
    public void onLoadConfiguration( String path ) {
        presenter.loadConfiguration(path);
    }

    /** Événement utilisateur : demander à consulter les résultats de la simulation. */
    public void onRequestResults() {
        presenter.displayResults();
    }
}
