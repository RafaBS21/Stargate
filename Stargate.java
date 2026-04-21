import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

interface IShip {
    String getDescription();
    double getCost();
}

class BaseShip implements IShip {
    private String name;
    public BaseShip(String name) { this.name = name; }
    public String getDescription() { return "Nave Base [" + name + "]"; }
    public double getCost() { return 1000.0; }
}

abstract class ShipDecorator implements IShip {
    protected IShip ship;
    public ShipDecorator(IShip ship) { this.ship = ship; }
    public String getDescription() { return ship.getDescription(); }
    public double getCost() { return ship.getCost(); }
}

class ShieldComponent extends ShipDecorator {
    public ShieldComponent(IShip ship) { super(ship); }
    public String getDescription() { return super.getDescription() + " + Escudos de Plasma"; }
    public double getCost() { return super.getCost() + 500.0; }
}

class EngineComponent extends ShipDecorator {
    public EngineComponent(IShip ship) { super(ship); }
    public String getDescription() { return super.getDescription() + " + Propulsor Warp"; }
    public double getCost() { return super.getCost() + 800.0; }
}

class Mission {
    private String missionName;
    private IShip ship;
    private String objective;
    private List<String> log = new ArrayList<>();

    public void setMissionName(String name) { this.missionName = name; }
    public void setShip(IShip ship) { this.ship = ship; }
    public void setObjective(String objective) { this.objective = objective; }
    public void addLog(String entry) { log.add(entry); }

    public void showReport() {
        System.out.println("\n--- REPORTE FINAL DE MISIÓN STELLARIS ---");
        System.out.println("Misión: " + missionName);
        System.out.println("Configuración: " + ship.getDescription());
        System.out.println("Costo Total: $" + ship.getCost());
        System.out.println("Objetivo: " + objective);
        System.out.println("Eventos:");
        log.forEach(e -> System.out.println("- " + e));
    }
}

class MissionBuilder {
    private Mission mission = new Mission();

    public MissionBuilder setName(String name) { mission.setMissionName(name); return this; }
    public MissionBuilder setShip(String shipName) { mission.setShip(new BaseShip(shipName)); return this; }
    public MissionBuilder setObjective(String objective) { mission.setObjective(objective); return this; }
    public Mission build() { return mission; }
}

interface IMissionState {
    void execute(MissionContext context);
}

class LaunchState implements IMissionState {
    public void execute(MissionContext context) {
        context.getMission().addLog("Despegue exitoso. Saliendo de la atmósfera.");
        System.out.println("[SISTEMA]: La nave ha despegado.");
        context.setState(new ExplorationState());
    }
}

class ExplorationState implements IMissionState {
    public void execute(MissionContext context) {
        context.getMission().addLog("Explorando sector desconocido. Recolectando datos.");
        System.out.println("[SISTEMA]: Nave en fase de exploración científica...");
    }
}

class MissionContext {
    private IMissionState state;
    private Mission mission;

    public MissionContext(Mission mission) {
        this.mission = mission;
        this.state = new LaunchState();
    }

    public void setState(IMissionState state) { this.state = state; }
    public Mission getMission() { return mission; }
    public void next() { state.execute(this); }
}

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        MissionBuilder builder = new MissionBuilder();
        Mission myMission = builder.setName("Odisea Galáctica")
                                   .setShip("Stellar-X")
                                   .setObjective("Explorar Proxima Centauri")
                                   .build();

        System.out.println("Desea agregar Escudos? (s/n)");
        if(scanner.nextLine().equalsIgnoreCase("s")) {
            myMission.setShip(new ShieldComponent(myMission.getShip() == null ? new BaseShip("Stellar-X") : (IShip)null)); 
           
           
            myMission.setShip(new ShieldComponent(new BaseShip("Stellar-X")));
        }
        
        myMission.setShip(new EngineComponent(myMission.getShip()));

        System.out.println("\nConfiguración lista: " + myMission.getShip().getDescription());

        MissionContext simulation = new MissionContext(myMission);
        
        System.out.println("\nPresione ENTER para despegar...");
        scanner.nextLine();
        simulation.next();

        System.out.println("Presione ENTER para iniciar exploración...");
        scanner.nextLine();
        simulation.next();

        myMission.showReport();
        scanner.close();
    }
}
