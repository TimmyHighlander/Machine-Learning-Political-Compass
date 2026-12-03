public class TrainingThread extends Thread {
    private Neuron hidden1;
    private Neuron hidden2;
    private Neuron hidden3;
    private Neuron outputNeuron;
    private double[][] inputs;
    private double[] targets;
    private double learningrate;
    private int epochs;
    private volatile boolean isTraining = true;
    private volatile int currentEpoch = 0;

    public TrainingThread(Neuron h1, Neuron h2, Neuron h3, Neuron out,
                          double[][] inputs, double[] targets,
                          double learningrate, int epochs) {
        this.hidden1 = h1;
        this.hidden2 = h2;
        this.hidden3 = h3;
        this.outputNeuron = out;
        this.inputs = inputs;
        this.targets = targets;
        this.learningrate = learningrate;
        this.epochs = epochs;
    }

    @Override
    public void run() {
        while (currentEpoch < epochs) {
            for (int r = 0; r < inputs.length; r++) {
                double in0 = inputs[r][0];
                double in1 = inputs[r][1];
                double target = targets[r];

                // forwarding
                double[] inputIniziali = {in0, in1};
                hidden1.neuronForwards(inputIniziali);
                hidden2.neuronForwards(inputIniziali);
                hidden3.neuronForwards(inputIniziali);
                double[] inputPerOutput = {hidden1.output, hidden2.output, hidden3.output};
                outputNeuron.neuronForwards(inputPerOutput);

                // backward (calcolo di tutti i delta prima di toccare i pesi)
                double erroreOutput = outputNeuron.output - target;
                //error is erroreOutput^2 so derivative makes the *2 appear. cost=(o-t)^2 dE/do
                outputNeuron.delta = outputNeuron.sigmoidDerivative() * 2.0 * erroreOutput; //dE/do * do/dz
                //dE/dz_out * dz_out/dh1 * dh1/dz1 |
                hidden1.delta = outputNeuron.delta * outputNeuron.weights[0] * hidden1.sigmoidDerivative();
                hidden2.delta = outputNeuron.delta * outputNeuron.weights[1] * hidden2.sigmoidDerivative();
                hidden3.delta = outputNeuron.delta * outputNeuron.weights[2] * hidden3.sigmoidDerivative();

                // aggiornamento pesi e bias (discesa del gradiente)
                hidden1.weights[0] -= learningrate * (hidden1.delta * in0);
                hidden1.weights[1] -= learningrate * (hidden1.delta * in1);
                hidden1.bias       -= learningrate *  hidden1.delta;
                hidden2.weights[0] -= learningrate * (hidden2.delta * in0);
                hidden2.weights[1] -= learningrate * (hidden2.delta * in1);
                hidden2.bias       -= learningrate *  hidden2.delta;
                hidden3.weights[0] -= learningrate * (hidden3.delta * in0);
                hidden3.weights[1] -= learningrate * (hidden3.delta * in1);
                hidden3.bias       -= learningrate *  hidden3.delta;
                outputNeuron.weights[0] -= learningrate * (outputNeuron.delta * hidden1.output);
                outputNeuron.weights[1] -= learningrate * (outputNeuron.delta * hidden2.output);
                outputNeuron.weights[2] -= learningrate * (outputNeuron.delta * hidden3.output);
                outputNeuron.bias       -= learningrate *  outputNeuron.delta;
            }
            currentEpoch++;
            try {
                Thread.sleep(1);   // rallenta apposta per rendere visibile la ProgressBar
            } catch (InterruptedException e) {
                break;
            }
        }
        isTraining = false;
    }

    public int getCurrentEpoch() {
        return currentEpoch;
    }

    public boolean isTraining() {
        return isTraining;
    }
}