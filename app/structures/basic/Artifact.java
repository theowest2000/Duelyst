package structures.basic;

import akka.actor.ActorRef;
import commands.BasicCommands;

public class Artifact {
    private int robustness = 3;
    private boolean broken = false;

    public int getRobustness() { return robustness; }

    public void decreaseRobustness(int amount, ActorRef out) {
        robustness -= amount;
        if (robustness <= 0) {
            broken = true;
            BasicCommands.addPlayer1Notification(out, "Horn of the Forsaken has been broken!", 4);
        }
    }

    public boolean isBroken() { return broken; }
}
