package Pickup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class PickupManager {

    private List<PickupCommand> executedCommands = new ArrayList<>();

    public void executeCommand(PickupCommand command) {
        command.execute();
        executedCommands.add(command);
    }

//    public List<PickupCommand> getExecutedCommands() {
//        return Collections.unmodifiableList(executedCommands);
//    }
}