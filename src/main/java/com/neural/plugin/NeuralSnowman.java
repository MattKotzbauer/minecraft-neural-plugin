package com.neural.plugin;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.util.Vector;

/**
 * A snowman controlled by a neural network
 * The network learns to move based on player position
 */
public class NeuralSnowman {
    private final Snowman snowman;
    private final NeuralNetwork brain;
    private final Player owner;

    // Training stats
    private int trainingSteps = 0;
    private double totalReward = 0;
    private double previousDistance = -1;

    // Movement parameters
    private static final double MOVE_SPEED = 0.3;
    private static final double INPUT_NORMALIZATION = 10.0; // Normalize distance to roughly [-1, 1]

    public NeuralSnowman(Snowman snowman, Player owner) {
        this.snowman = snowman;
        this.owner = owner;
        this.brain = new NeuralNetwork();

        // Prevent snowman from melting and make it invulnerable for demo
        snowman.setCustomName("§bNeural Snowman");
        snowman.setCustomNameVisible(true);
    }

    /**
     * Think and act based on current state
     * @param autoTrain Whether to automatically train based on results
     */
    public void update(boolean autoTrain) {
        if (!snowman.isValid() || !owner.isOnline()) {
            return;
        }

        Location snowmanLoc = snowman.getLocation();
        Location playerLoc = owner.getLocation();

        // Calculate distance before movement
        double distanceBefore = snowmanLoc.distance(playerLoc);

        // Prepare input: relative X position (normalized)
        double relativeX = (playerLoc.getX() - snowmanLoc.getX()) / INPUT_NORMALIZATION;
        relativeX = Math.max(-1, Math.min(1, relativeX)); // Clamp to [-1, 1]

        double[] input = new double[]{relativeX};

        // Get neural network decision
        double[] output = brain.forward(input);

        // Convert output (0 to 1) to movement direction (-1 to 1)
        // output[0] < 0.5 means move left (negative), > 0.5 means move right (positive)
        double moveDirection = (output[0] - 0.5) * 2; // Maps [0,1] to [-1,1]

        // Apply movement
        Vector velocity = new Vector(moveDirection * MOVE_SPEED, 0, 0);
        snowman.setVelocity(velocity);

        // Training: calculate reward based on whether it got closer
        if (autoTrain && previousDistance >= 0) {
            double distanceAfter = snowmanLoc.distance(playerLoc);
            double reward = calculateReward(distanceBefore, distanceAfter);

            brain.trainWithReward(input, reward);

            trainingSteps++;
            totalReward += reward;
        }

        previousDistance = distanceBefore;
    }

    /**
     * Calculate reward signal
     * Positive if snowman moved closer to player, negative if further
     */
    private double calculateReward(double distanceBefore, double distanceAfter) {
        double distanceChange = distanceBefore - distanceAfter;

        // Reward proportional to how much closer it got
        // Normalize to roughly [-1, 1]
        double reward = distanceChange * 2.0;

        // Clamp reward
        return Math.max(-1, Math.min(1, reward));
    }

    /**
     * Supervised training: teach it to move towards player
     */
    public void trainStep() {
        Location snowmanLoc = snowman.getLocation();
        Location playerLoc = owner.getLocation();

        double relativeX = (playerLoc.getX() - snowmanLoc.getX()) / INPUT_NORMALIZATION;
        relativeX = Math.max(-1, Math.min(1, relativeX));

        double[] input = new double[]{relativeX};

        // Target: move in the direction of the player
        // If player is to the right (relativeX > 0), output should be > 0.5
        // If player is to the left (relativeX < 0), output should be < 0.5
        double targetOutput = (relativeX + 1.0) / 2.0; // Map [-1,1] to [0,1]

        double[] target = new double[]{targetOutput};

        brain.train(input, target);
        trainingSteps++;
    }

    public Snowman getSnowman() {
        return snowman;
    }

    public NeuralNetwork getBrain() {
        return brain;
    }

    public Player getOwner() {
        return owner;
    }

    public int getTrainingSteps() {
        return trainingSteps;
    }

    public double getAverageReward() {
        return trainingSteps > 0 ? totalReward / trainingSteps : 0;
    }

    public void resetBrain() {
        brain.reset();
        trainingSteps = 0;
        totalReward = 0;
        previousDistance = -1;
    }

    public String getStats() {
        return String.format("§6Neural Snowman Stats:\n" +
                        "§eTraining Steps: §f%d\n" +
                        "§eAverage Reward: §f%.3f\n" +
                        "§eLearning Rate: §f%.3f",
                trainingSteps,
                getAverageReward(),
                brain.getLearningRate());
    }
}
