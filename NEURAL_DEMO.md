# Neural Network Demo - Usage Guide

## What You've Built

A working neural network that controls a snowman in Minecraft! The network learns to move towards you using:

- **Architecture**: 1 input → 2 hidden neurons → 1 output
- **Input**: Your relative X position (normalized)
- **Output**: Movement direction (left/right)
- **Learning**: Real-time reinforcement learning + supervised training

## How to Use

### 1. Restart the Server

The plugin has been updated. Restart your server:
```bash
# Stop the current server (type 'stop' in the console)
# Then run:
.\run-server.bat
```

### 2. Spawn a Neural Snowman

In-game, run:
```
/neural spawn
```

This spawns a snowman with a random neural network. It will immediately start learning!

### 3. Watch It Learn (Real-time Reinforcement Learning)

The snowman automatically learns by trial and error:
- When it moves **closer** to you = **positive reward**
- When it moves **further** from you = **negative reward**
- The neural network adjusts its weights based on these rewards

Just walk around and watch it figure out how to follow you!

### 4. Speed Up Training (Supervised Learning)

Want to teach it faster? Use supervised training:
```
/neural train 100
```

This runs 100 training steps where you explicitly teach it "move towards the player."

### 5. Check Stats

See how well it's learning:
```
/neural stats
```

Shows:
- **Training Steps**: How many updates the network has received
- **Average Reward**: How well it's performing (higher = better)
- **Learning Rate**: How fast it adapts (0.1 by default)

### 6. Experiment!

#### Reset the Brain
```
/neural reset
```
Randomizes all weights - the snowman forgets everything and starts over.

#### View Network Info
```
/neural info
```
Shows the network architecture and current stats.

#### Remove Snowman
```
/neural stop
```
Removes your neural snowman.

## How It Works

### Neural Network Structure

```
Input Layer (1 neuron)
    |
    | [Weights]
    ↓
Hidden Layer (2 neurons with sigmoid activation)
    |
    | [Weights]
    ↓
Output Layer (1 neuron with sigmoid activation)
```

### The Learning Process

**Forward Propagation:**
1. Input: (Player X - Snowman X) / 10  →  normalized to [-1, 1]
2. Hidden neurons activate using sigmoid: `σ(weight * input + bias)`
3. Output neuron decides: < 0.5 = move left, > 0.5 = move right

**Backpropagation:**
1. Calculate error between prediction and target
2. Compute gradients layer by layer (chain rule)
3. Update weights: `weight += learningRate * gradient`

**Reinforcement Learning:**
- After each action, calculate reward based on distance change
- Use reward to nudge the network towards better decisions
- Over time, it discovers the pattern: "move towards player = good"

## Expected Behavior

### Initial Spawning (Random Weights)
The snowman will move randomly - it doesn't know what to do yet.

### After ~50-100 Steps
It should start showing a slight preference for moving towards you.

### After ~500+ Steps
It should consistently move in your direction, though not perfectly.

### After Training Command
`/neural train 100` gives it supervised examples, making it learn much faster.

## Troubleshooting

**Snowman not moving?**
- Make sure you're on the same X-axis level
- Try running `/neural train 50` to give it some initial training

**Snowman moving away?**
- The weights might have initialized poorly
- Use `/neural reset` to restart with new random weights
- Then use `/neural train 100` for supervised learning

**Learning very slowly?**
- This is normal! Real neural networks need lots of data
- Use `/neural train` to speed things up
- Move around more to give it varied training data

## What's Next?

Now that you have a working neural network, you can:

1. **Add more inputs**: Z-axis position, distance, mob type
2. **Add more outputs**: Forward/backward movement, jumping
3. **Bigger networks**: More hidden layers, more neurons
4. **Different behaviors**: Fleeing, circling, pathfinding
5. **Multiple mobs**: Coordinate multiple neural agents
6. **Visualization**: Display weights/activations with particles
7. **Save/load networks**: Persist trained networks to disk

## Technical Details

**Files Created:**
- `NeuralNetwork.java` - Core neural network implementation (src/main/java/com/neural/plugin/NeuralNetwork.java:1)
- `NeuralSnowman.java` - Entity controller with RL loop (src/main/java/com/neural/plugin/NeuralSnowman.java:1)
- `NeuralPlugin.java` - Plugin main class with commands (src/main/java/com/neural/plugin/NeuralPlugin.java:1)

**Key Features:**
- Sigmoid activation function
- Backpropagation with gradient descent
- Real-time reinforcement learning
- Supervised training option
- Per-player snowman tracking
- Automatic cleanup on disconnect

**Performance:**
- Updates every tick (20 times/second)
- Minimal computational overhead
- Scales to multiple players/snowmen

Enjoy your neural network-powered Minecraft mobs! 🧠❄️
