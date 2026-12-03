public class Neuron {
    double[] weights;
    double bias;
    double output;
    double delta;

    public Neuron(int numInputs) {
        this.weights = new double[numInputs];
        for (int i = 0; i < numInputs; ++i) {
            this.weights[i] = Math.random() * 2.0 - 1.0;
        }
        this.bias = Math.random() * 2.0 - 1.0;
    }

    public double neuronForwards(double[] inputs) {
        double sum = this.bias;
        for (int i = 0; i < this.weights.length; ++i) {
            sum += inputs[i] * this.weights[i];
        }
        this.output = this.sigmoid(sum);
        return this.output;
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    public double sigmoidDerivative() {
        return this.output * (1.0 - this.output);
    }
}