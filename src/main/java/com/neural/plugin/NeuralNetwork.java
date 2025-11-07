package com.neural.plugin;

import java.util.Random;

/**
 * Simple feedforward neural network with backpropagation
 * Architecture: 1 input -> 2 hidden -> 1 output
 */
public class NeuralNetwork {
    private static final Random random = new Random();

    // Network architecture
    private final int inputSize = 1;
    private final int hiddenSize = 2;
    private final int outputSize = 1;

    // Weights and biases
    private double[][] weightsInputHidden;  // [inputSize][hiddenSize]
    private double[] biasHidden;            // [hiddenSize]
    private double[][] weightsHiddenOutput; // [hiddenSize][outputSize]
    private double[] biasOutput;            // [outputSize]

    // Learning rate
    private double learningRate = 0.1;

    // Layer activations (stored for backprop)
    private double[] inputLayer;
    private double[] hiddenLayer;
    private double[] outputLayer;

    public NeuralNetwork() {
        // Initialize weights with random values between -1 and 1
        weightsInputHidden = new double[inputSize][hiddenSize];
        biasHidden = new double[hiddenSize];
        weightsHiddenOutput = new double[hiddenSize][outputSize];
        biasOutput = new double[outputSize];

        randomizeWeights();
    }

    private void randomizeWeights() {
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < hiddenSize; j++) {
                weightsInputHidden[i][j] = random.nextDouble() * 2 - 1;
            }
        }

        for (int i = 0; i < hiddenSize; i++) {
            biasHidden[i] = random.nextDouble() * 2 - 1;
            for (int j = 0; j < outputSize; j++) {
                weightsHiddenOutput[i][j] = random.nextDouble() * 2 - 1;
            }
        }

        for (int i = 0; i < outputSize; i++) {
            biasOutput[i] = random.nextDouble() * 2 - 1;
        }
    }

    /**
     * Forward propagation
     */
    public double[] forward(double[] input) {
        if (input.length != inputSize) {
            throw new IllegalArgumentException("Input size mismatch");
        }

        this.inputLayer = input.clone();

        // Calculate hidden layer
        hiddenLayer = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double sum = biasHidden[j];
            for (int i = 0; i < inputSize; i++) {
                sum += input[i] * weightsInputHidden[i][j];
            }
            hiddenLayer[j] = sigmoid(sum);
        }

        // Calculate output layer
        outputLayer = new double[outputSize];
        for (int k = 0; k < outputSize; k++) {
            double sum = biasOutput[k];
            for (int j = 0; j < hiddenSize; j++) {
                sum += hiddenLayer[j] * weightsHiddenOutput[j][k];
            }
            outputLayer[k] = sigmoid(sum);
        }

        return outputLayer.clone();
    }

    /**
     * Train using backpropagation
     * @param input Input values
     * @param target Target output values
     */
    public void train(double[] input, double[] target) {
        // Forward pass
        forward(input);

        // Calculate output layer error
        double[] outputError = new double[outputSize];
        double[] outputDelta = new double[outputSize];
        for (int k = 0; k < outputSize; k++) {
            outputError[k] = target[k] - outputLayer[k];
            outputDelta[k] = outputError[k] * sigmoidDerivative(outputLayer[k]);
        }

        // Calculate hidden layer error
        double[] hiddenError = new double[hiddenSize];
        double[] hiddenDelta = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            hiddenError[j] = 0;
            for (int k = 0; k < outputSize; k++) {
                hiddenError[j] += outputDelta[k] * weightsHiddenOutput[j][k];
            }
            hiddenDelta[j] = hiddenError[j] * sigmoidDerivative(hiddenLayer[j]);
        }

        // Update weights and biases (hidden -> output)
        for (int j = 0; j < hiddenSize; j++) {
            for (int k = 0; k < outputSize; k++) {
                weightsHiddenOutput[j][k] += learningRate * outputDelta[k] * hiddenLayer[j];
            }
        }
        for (int k = 0; k < outputSize; k++) {
            biasOutput[k] += learningRate * outputDelta[k];
        }

        // Update weights and biases (input -> hidden)
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < hiddenSize; j++) {
                weightsInputHidden[i][j] += learningRate * hiddenDelta[j] * inputLayer[i];
            }
        }
        for (int j = 0; j < hiddenSize; j++) {
            biasHidden[j] += learningRate * hiddenDelta[j];
        }
    }

    /**
     * Train with reinforcement learning using reward signal
     * @param input Input values
     * @param reward Reward signal (positive = good, negative = bad)
     */
    public void trainWithReward(double[] input, double reward) {
        // Use current output as baseline and adjust based on reward
        double[] output = forward(input);

        // Adjust target based on reward
        // If reward is positive, reinforce current action
        // If reward is negative, push away from current action
        double[] target = new double[outputSize];
        for (int i = 0; i < outputSize; i++) {
            if (reward > 0) {
                // Reinforce: push output closer to 1 or 0 (more extreme)
                target[i] = output[i] + reward * (output[i] > 0.5 ? 0.1 : -0.1);
            } else {
                // Punish: push output towards opposite
                target[i] = output[i] - Math.abs(reward) * (output[i] > 0.5 ? 0.1 : -0.1);
            }
            target[i] = Math.max(0, Math.min(1, target[i])); // Clamp to [0, 1]
        }

        train(input, target);
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    private double sigmoidDerivative(double sigmoidOutput) {
        return sigmoidOutput * (1.0 - sigmoidOutput);
    }

    public void setLearningRate(double rate) {
        this.learningRate = rate;
    }

    public double getLearningRate() {
        return learningRate;
    }

    public void reset() {
        randomizeWeights();
    }

    public String getWeightsSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Neural Network Weights:\n");
        sb.append("Input->Hidden:\n");
        for (int i = 0; i < inputSize; i++) {
            for (int j = 0; j < hiddenSize; j++) {
                sb.append(String.format("  W[%d][%d] = %.3f\n", i, j, weightsInputHidden[i][j]));
            }
        }
        sb.append("Hidden->Output:\n");
        for (int j = 0; j < hiddenSize; j++) {
            for (int k = 0; k < outputSize; k++) {
                sb.append(String.format("  W[%d][%d] = %.3f\n", j, k, weightsHiddenOutput[j][k]));
            }
        }
        return sb.toString();
    }
}
