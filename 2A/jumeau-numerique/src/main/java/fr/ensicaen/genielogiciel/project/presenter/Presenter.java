package fr.ensicaen.genielogiciel.project.presenter;

import fr.ensicaen.genielogiciel.project.model.IMachine;
import fr.ensicaen.genielogiciel.project.model.Machine;
import fr.ensicaen.genielogiciel.project.model.MachineState;
import fr.ensicaen.genielogiciel.project.model.Robot;
import fr.ensicaen.genielogiciel.project.model.Stock;
import fr.ensicaen.genielogiciel.project.model.SimulationClock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import java.util.Properties;
import java.util.function.Supplier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.Writer;
import java.io.Reader;
import java.io.IOException;

public final class Presenter {
    public interface RobotOrders {
        void resume();
        void pause();
        void serve(String machineId, IMachine machine);
    }

    private Thread simulationThread;
    private Stock finishedStock = new Stock();

    /** Appelée par la View, par exemple avec Platform::runLater comme dispatcher.
     * L'attente reste sur un thread de travail ; modèle et affichage sont exécutés
     * sur le thread choisi par la View. Une seule impulsion peut être en attente.
     */
    public synchronized void launchSimulation(long intervalMillis,
            java.util.function.Consumer<Runnable> viewDispatcher) {
        if (intervalMillis <= 0) throw new IllegalArgumentException("L'intervalle doit être positif.");
        Objects.requireNonNull(viewDispatcher);
        if (simulationThread != null && simulationThread.isAlive()) return;
        if (state == State.PAUSED) resumeSimulation();
        else startSimulation();
        if (state != State.RUNNING) return;
        java.util.concurrent.atomic.AtomicBoolean pending = new java.util.concurrent.atomic.AtomicBoolean();
        simulationThread = new Thread(() -> {
            Thread owner = Thread.currentThread();
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    synchronized (Presenter.this) {
                        if (state != State.RUNNING && state != State.PAUSED) break;
                    }
                    Thread.sleep(intervalMillis);
                    if (!pending.compareAndSet(false, true)) continue;
                    viewDispatcher.accept(() -> {
                        try {
                            synchronized (Presenter.this) {
                                if (simulationThread == owner && state == State.RUNNING) tick();
                            }
                        } catch (RuntimeException exception) {
                            stopSimulation();
                            view.displayMessage(exception.getMessage(), true);
                        } finally {
                            pending.set(false);
                        }
                    });
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                viewDispatcher.accept(this::stopSimulation);
            } catch (RuntimeException exception) {
                viewDispatcher.accept(() -> {
                    stopSimulation();
                    view.displayMessage(exception.getMessage(), true);
                });
            }
        }, "simulation-clock");
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    /** À exécuter sur un thread de travail, jamais sur le thread JavaFX.
     * Un intervalle représente stepMinutes à vitesse 1 ; tick applique le multiplicateur.
     * Les commandes pauseSimulation/resumeSimulation/stopSimulation restent accessibles
     * à l'application pendant l'exécution. Les méthodes synchronisées sérialisent ces appels.
     */
    public void runSimulationLoop(long intervalMillis) throws InterruptedException {
        if (intervalMillis <= 0) throw new IllegalArgumentException("L'intervalle doit être positif.");
        try {
            while (true) {
                // Ne pas garder le verrou pendant l'attente : pause, reprise et arrêt doivent rester possibles.
                synchronized (this) {
                    if (state != State.RUNNING && state != State.PAUSED) return;
                }
                Thread.sleep(intervalMillis);
                synchronized (this) {
                    // Le temps de pause n'est jamais rattrapé : seul un pas actif appelle tick().
                    if (state == State.RUNNING) tick();
                }
            }
        } finally {
            // Assurer l'arrêt du robot même en cas d'interruption ou d'erreur du modèle.
            synchronized (this) {
                if (state == State.RUNNING || state == State.PAUSED) stopSimulation();
            }
        }
    }

    private RobotOrders robot;
    private String robotMachineId;
    private final Random random = new Random();

    private enum State { READY, RUNNING, PAUSED, STOPPED, FINISHED }
    private final IView view;
    private String language = "fr";
    private String robotRule = "R1";
    private double speed = 1;
    private double pendingTicks;
    private int nextMachineId = 1;
    private final Map<String, Supplier<IMachine>> catalog = new LinkedHashMap<>();
    private final Map<String, String> machineTypes = new LinkedHashMap<>();
    private final Map<String, IMachine> machines;
    private final Map<String, Double> workingMinutes = new LinkedHashMap<>();
    private SimulationClock clock;
    private State state = State.READY;
    private double durationMinutes = 480;
    private double stepMinutes = 1;

    public Presenter(IView view, Map<String, IMachine> machines) {
        this.view = Objects.requireNonNull(view);
        this.machines = new LinkedHashMap<>(Objects.requireNonNull(machines));
        this.machines.forEach((id, machine) -> {
            Objects.requireNonNull(id);
            Objects.requireNonNull(machine);
            workingMinutes.put(id, 0.0);
        });
        clock = createClock();
    }

    private SimulationClock createClock() {
        SimulationClock result = new SimulationClock(durationMinutes, stepMinutes);
        result.addListener(minutes -> {
            machines.forEach((id, machine) -> {
                if (machine.isWorking()) workingMinutes.merge(id, minutes, Double::sum);
                machine.update(minutes);
            });
        });
        return result;
    }

    public synchronized void initialize() {
        if (robot == null) setRobot(new Robot());
        view.displayMachines(List.copyOf(machines.keySet()));
        view.displayMachineLayout(List.copyOf(machines.keySet()));
        view.displaySimulationCommands();
        view.displayResumeCommand();
        view.displayMachineCatalog(List.copyOf(catalog.keySet()));
        view.displayRobotRules(List.of("R1", "R2", "R3", "R4", "R5"));
        view.displayLanguage(language);
        displayConfigurationParameters();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
    }

    public synchronized void setSimulationDuration(String enteredMinutes) {
        requireConfigurable();
        double value = parsePositiveNumber(enteredMinutes);
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Invalid duration");
        durationMinutes = value;
        if (state == State.READY) clock = createClock();
        displayConfigurationParameters();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
    }

    // Le Presenter commande le modèle ; les événements JavaFX restent dans la View.
    public synchronized void startSimulation() {
        if (state == State.RUNNING || state == State.PAUSED || machines.isEmpty()) return;
        if (robot == null) setRobot(new Robot());
        if (state != State.READY) {
            if (machineTypes.size() != machines.size()) {
                view.displayMessage(localizedMessage("Recréez les machines avant de relancer.", "Recreate the machines before restarting."), true);
                return;
            }
            Map<String, IMachine> fresh = new LinkedHashMap<>();
            machines.keySet().forEach(id -> fresh.put(id, Objects.requireNonNull(catalog.get(machineTypes.get(id)).get())));
            machines.clear();
            machines.putAll(fresh);
        }
        finishedStock = new Stock();
        workingMinutes.replaceAll((id, value) -> 0.0);
        pendingTicks = 0;
        robotMachineId = null;
        clock = createClock();
        state = State.RUNNING;
        robot.resume();
        orderRobot();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
    }

    // Un appel correspond à une impulsion de la boucle ; la vitesse fixe le nombre de pas simulés.
    public synchronized void tick() {
        if (state != State.RUNNING) return;
        pendingTicks += speed;
        while (pendingTicks >= 1 && !clock.isFinished()) {
            clock.tick();
            orderRobot();
            pendingTicks -= 1;
        }
        if (clock.isFinished()) {
            for (int i = 1; i < machines.size(); i++) orderRobot();
            state = State.FINISHED;
            robot.pause();
        }
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
        if (state == State.FINISHED) displayResults();
    }

    public synchronized void pauseSimulation() {
        if (state != State.RUNNING) return;
        robot.pause();
        machines.values().forEach(IMachine::pause);
        state = State.PAUSED;
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
    }

    public synchronized void resumeSimulation() {
        if (state != State.PAUSED) return;
        machines.values().forEach(IMachine::unpause);
        state = State.RUNNING;
        robot.resume();
        orderRobot();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
    }

    public synchronized void stopSimulation() {
        if (state != State.RUNNING && state != State.PAUSED) return;
        if (state == State.RUNNING) machines.values().forEach(IMachine::pause);
        robot.pause();
        state = State.STOPPED;
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
        updateSimulationButtons();
    }

    public synchronized void breakMachine(String machineId) {
        if (state == State.PAUSED) findMachine(machineId).unpause();
        findMachine(machineId).setFailingStatus(true);
        if (state == State.PAUSED) findMachine(machineId).pause();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
    }

    public synchronized void repairMachine(String machineId) {
        if (state == State.PAUSED) findMachine(machineId).unpause();
        findMachine(machineId).setFailingStatus(false);
        if (state == State.PAUSED) findMachine(machineId).pause();
        view.displayElapsedTime(clock.getElapsedMinutes(), clock.getDurationMinutes());
        displayMachineStates();
    }

    private IMachine findMachine(String id) {
        IMachine result = machines.get(id);
        if (result == null) throw new IllegalArgumentException("Unknown machine: " + id);
        return result;
    }

    public synchronized void displayMachineStates() {
        machines.forEach((id, machine) -> {
            view.displayMachineState(id, machine.getState().name());
            view.displayMachiningPiece(id, machine.isWorking());
            MachineStockState stockState = machine.getState() == MachineState.WAITING
                ? MachineStockState.FINISHED : MachineStockState.EMPTY;
            view.displayMachineStock(id, stockState);
            double elapsed = clock.getElapsedMinutes();
            view.displayMachineEngagement(id, elapsed == 0 ? 0 : workingMinutes.get(id) / elapsed);
        });
    }

    public synchronized void displayResults() {
        StringBuilder result = new StringBuilder(localizedMessage("Lots usinés par machine (cumul) :", "Processed lots per machine (cumulative):"))
            .append(System.lineSeparator());
        machines.forEach((id, machine) -> result.append(id).append(": ")
            .append(machine.getFinishedPiles()).append(System.lineSeparator()));
        view.displayFinalResults(result.toString());
    }

    /** Raccordement au modèle actuel : les machines M1 sont alimentées depuis le stock brut
     * et leurs sorties vont au stock fini. Le routage M1/M2/M3 n'est pas encore exposé par le modèle.
     */
    public synchronized void setRobot(Robot modelRobot) {
        Objects.requireNonNull(modelRobot);
        for (IMachine machine : machines.values()) {
            if (!(machine instanceof Machine)) throw new IllegalArgumentException("Le Robot nécessite des instances de Machine.");
        }
        setRobot(new RobotOrders() {
            public void resume() { modelRobot.setResumed(); }
            public void pause() { modelRobot.setPaused(); }
            public void serve(String id, IMachine machine) {
                if (modelRobot.isPaused()) return;
                if (!(machine instanceof Machine concrete)) throw new IllegalArgumentException("Machine incompatible avec Robot");
                // Gestes envoyés dans l'ordre de la démo de la vue (#18) : la vue montre un geste de bras à la fois.
                if (concrete.getState() == MachineState.WAITING) {
                    // Le lot usiné attend sur le stockMachine.
                    view.displayMachineState(id, MachineState.WAITING.name());
                    view.displayMachiningPiece(id, false);
                    view.displayMachineStock(id, MachineStockState.FINISHED);
                    view.displayRobotArm(RobotArmTarget.NONE, false);
                    // Le robot reprend le lot usiné...
                    modelRobot.takePiece(concrete);
                    view.displayMachineStock(id, MachineStockState.EMPTY);
                    view.displayMachineState(id, concrete.getState().name());
                    view.displayRobotArm(RobotArmTarget.MACHINE_STOCK, true);
                    // ... le porte au stock de produits finis et l'y dépose.
                    view.displayRobotArm(RobotArmTarget.FINISHED_STOCK, true);
                    modelRobot.dropPiece(finishedStock);
                    view.displayFinishedStock(id, finishedStock.getStock());
                    view.displayTotalFinishedPieces(finishedStock.getStock());
                    view.displayRobotArm(RobotArmTarget.NONE, false);
                }
                if (!clock.isFinished() && concrete.needsRobot() && !concrete.isFailing()) {
                    // Le robot prend un lot brut...
                    modelRobot.takePiece();
                    view.displayRawStock(id);
                    view.displayRobotArm(RobotArmTarget.RAW_STOCK, true);
                    // ... le pose sur le stockMachine...
                    modelRobot.dropPiecepiece(concrete);
                    view.displayMachineStock(id, MachineStockState.RAW);
                    view.displayRobotArm(RobotArmTarget.MACHINE_STOCK, false);
                    // ... puis la machine le prend et l'usine.
                    view.displayMachineStock(id, MachineStockState.EMPTY);
                    view.displayMachiningPiece(id, concrete.isWorking());
                    view.displayMachineState(id, concrete.getState().name());
                    view.displayRobotArm(RobotArmTarget.NONE, false);
                }
            }
        });
    }

    public synchronized void setRobot(RobotOrders robot) {
        requireConfigurable();
        this.robot = Objects.requireNonNull(robot);
        robotMachineId = null;
        updateSimulationButtons();
    }

    public synchronized void orderRobot() {
        if (state != State.RUNNING) return;
        List<String> layout = List.copyOf(machines.keySet());
        List<String> calls = layout.stream()
            .filter(id -> !machines.get(id).isFailing()
                && ((!clock.isFinished() && machines.get(id).needsRobot())
                    || machines.get(id).getState() == MachineState.WAITING)).toList();
        if (calls.isEmpty()) return;
        int position = robotMachineId == null ? 0 : Math.max(0, layout.indexOf(robotMachineId));
        // À distance égale, l'ordre de la ligne départage les appels.
        String target = switch (robotRule) {
            case "R1" -> calls.get(0);
            case "R2" -> calls.get(calls.size() - 1);
            case "R3" -> calls.stream().min(Comparator.comparingInt(id -> Math.abs(layout.indexOf(id) - position))).orElseThrow();
            case "R4" -> calls.stream().max(Comparator.comparingInt(id -> Math.abs(layout.indexOf(id) - position))).orElseThrow();
            case "R5" -> calls.get(random.nextInt(calls.size()));
            default -> throw new IllegalStateException("Unknown robot rule");
        };
        // Le raccordement au Robot réalise le transfert et met à jour les stocks du modèle.
        robot.serve(target, machines.get(target));
        robotMachineId = target;
        view.displayRobot(layout.indexOf(target), "WORKING");
    }

    public synchronized void setCatalog(Map<String, Supplier<IMachine>> entries) {
        requireConfigurable();
        entries.forEach((id, factory) -> { Objects.requireNonNull(id); Objects.requireNonNull(factory); });
        if (!entries.keySet().containsAll(machineTypes.values())) throw new IllegalArgumentException("Catalog in use");
        catalog.clear();
        catalog.putAll(entries);
        if (view != null) view.displayMachineCatalog(List.copyOf(catalog.keySet()));
    }

    public synchronized void addMachine(String catalogId) {
        requireConfigurable();
        if (!catalog.containsKey(catalogId)) throw new IllegalArgumentException("Unknown catalog entry: " + catalogId);
        IMachine machine = Objects.requireNonNull(catalog.get(catalogId).get());
        String id;
        do { id = catalogId + "-" + nextMachineId++; } while (machines.containsKey(id));
        machines.put(id, machine);
        machineTypes.put(id, catalogId);
        workingMinutes.put(id, 0.0);
        displayMachineLayout();
    }

    public synchronized void removeMachine(String machineId) {
        requireConfigurable();
        findMachine(machineId);
        machines.remove(machineId);
        machineTypes.remove(machineId);
        workingMinutes.remove(machineId);
        displayMachineLayout();
    }

    public synchronized void moveMachine(String machineId, int targetIndex) {
        requireConfigurable();
        findMachine(machineId);
        if (targetIndex < 0 || targetIndex >= machines.size()) throw new IllegalArgumentException("Invalid position");
        List<String> ids = new ArrayList<>(machines.keySet());
        ids.remove(machineId);
        ids.add(targetIndex, machineId);
        Map<String, IMachine> ordered = new LinkedHashMap<>();
        ids.forEach(id -> ordered.put(id, machines.get(id)));
        machines.clear();
        machines.putAll(ordered);
        displayMachineLayout();
    }

    public synchronized void setRobotRule(String ruleId) {
        requireConfigurable();
        if (!List.of("R1", "R2", "R3", "R4", "R5").contains(ruleId)) throw new IllegalArgumentException("Unknown rule");
        robotRule = ruleId;
        displayConfigurationParameters();
    }

    public synchronized String getRobotRule() { return robotRule; }

    public synchronized void setSimulationSpeed(String enteredMultiplier) {
        requireConfigurable();
        double value = parsePositiveNumber(enteredMultiplier);
        if (value > 1000) throw new IllegalArgumentException("Speed exceeds 1000");
        speed = value;
        displayConfigurationParameters();
    }

    public synchronized void setLanguage(String languageTag) {
        requireConfigurable();
        if (!"fr".equals(languageTag) && !"en".equals(languageTag)) throw new IllegalArgumentException("Unknown language");
        language = languageTag;
        view.displayLanguage(language);
    }

    // Seuls les paramètres et les types de machines sont sauvegardés, pas une simulation en cours.
    public synchronized void saveConfiguration(String path) {
        requireConfigurable();
        if (machineTypes.size() != machines.size()) throw new IllegalStateException("Catalog types not provided for initial machines");
        Properties values = new Properties();
        values.setProperty("version", "1");
        values.setProperty("duration", Double.toString(durationMinutes));
        values.setProperty("rule", robotRule);
        values.setProperty("speed", Double.toString(speed));
        values.setProperty("language", language);
        values.setProperty("count", Integer.toString(machines.size()));
        int index = 0;
        for (String id : machines.keySet()) values.setProperty("machine." + index++, machineTypes.get(id));
        try (Writer out = Files.newBufferedWriter(Path.of(path))) {
            values.store(out, null);
        } catch (IOException exception) {
            view.displayMessage(localizedMessage("Sauvegarde impossible.", "Could not save configuration."), true);
        }
    }

    // Construire et valider la configuration avant de remplacer les données courantes.
    public synchronized void loadConfiguration(String path) {
        requireConfigurable();
        Properties values = new Properties();
        try (Reader in = Files.newBufferedReader(Path.of(path))) {
            values.load(in);
            if (!"1".equals(values.getProperty("version"))) throw new IllegalArgumentException("Unknown format");
            double duration = parsePositiveNumber(values.getProperty("duration"));
            double loadedSpeed = parsePositiveNumber(values.getProperty("speed"));
            String rule = values.getProperty("rule");
            String lang = values.getProperty("language");
            if (loadedSpeed > 1000 || !List.of("R1", "R2", "R3", "R4", "R5").contains(rule)
                    || !("fr".equals(lang) || "en".equals(lang))) throw new IllegalArgumentException("Invalid configuration");
            int count = Integer.parseInt(values.getProperty("count"));
            if (count < 0 || count > 10000) throw new IllegalArgumentException("Invalid machine count");
            Map<String, IMachine> loaded = new LinkedHashMap<>();
            Map<String, String> types = new LinkedHashMap<>();
            for (int i = 0; i < count; i++) {
                String type = values.getProperty("machine." + i);
                if (!catalog.containsKey(type)) throw new IllegalArgumentException("Unknown machine type");
                String id = type + "-" + (i + 1);
                loaded.put(id, Objects.requireNonNull(catalog.get(type).get()));
                types.put(id, type);
            }
            machines.clear(); machines.putAll(loaded);
            machineTypes.clear(); machineTypes.putAll(types);
            workingMinutes.clear(); loaded.keySet().forEach(id -> workingMinutes.put(id, 0.0));
            durationMinutes = duration; speed = loadedSpeed; robotRule = rule; language = lang;
            nextMachineId = count + 1;
            state = State.READY; pendingTicks = 0; clock = createClock();
            view.displayLanguage(language);
            view.displayLoadedParameters(durationMinutes, robotRule, speed, List.copyOf(machines.keySet()));
            robotMachineId = null;
            displayConfigurationParameters();
            displayMachineLayout();
            view.displayElapsedTime(0, durationMinutes);
            displayMachineStates();
        } catch (IOException | IllegalArgumentException exception) {
            view.displayMessage(localizedMessage("Configuration invalide ou illisible.", "Invalid or unreadable configuration."), true);
        }
    }

    private void requireConfigurable() {
        if (state == State.RUNNING || state == State.PAUSED) throw new IllegalStateException("Simulation in progress");
    }

    private double parsePositiveNumber(String text) {
        double value = Double.parseDouble(text);
        if (!Double.isFinite(value) || value <= 0) throw new IllegalArgumentException("Expected a positive finite value");
        return value;
    }

    private String localizedMessage(String french, String english) { return "en".equals(language) ? english : french; }

    private void displayConfigurationParameters() { view.displayParameters(durationMinutes, robotRule, speed); }

    private void displayMachineLayout() {
        view.displayMachines(List.copyOf(machines.keySet()));
        view.displayMachineLayout(List.copyOf(machines.keySet()));
        updateSimulationButtons();
    }

    private void updateSimulationButtons() {
        view.setCommandEnabled("start", (state == State.READY || ((state == State.STOPPED || state == State.FINISHED) && machineTypes.size() == machines.size())) && !machines.isEmpty() && robot != null);
        view.setCommandEnabled("pause", state == State.RUNNING);
        view.setCommandEnabled("resume", state == State.PAUSED);
        view.setCommandEnabled("stop", state == State.RUNNING || state == State.PAUSED);
    }
}
