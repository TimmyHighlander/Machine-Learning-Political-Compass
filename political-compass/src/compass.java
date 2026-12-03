import java.util.Scanner; //per user input

public class compass {
    static double learningrate;
    static Neuron hidden1;
    static Neuron hidden2;
    static Neuron hidden3;
    static Neuron outputNeuron;

    public static void forwarding(double input0, double input1) {
        double[] inputIniziali = {input0, input1};

        hidden1.neuronForwards(inputIniziali);
        hidden2.neuronForwards(inputIniziali);
        hidden3.neuronForwards(inputIniziali);

        double[] inputPerOutput = {hidden1.output, hidden2.output, hidden3.output};
        outputNeuron.neuronForwards(inputPerOutput);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        hidden1 = new Neuron(2);
        hidden2 = new Neuron(2);
        hidden3 = new Neuron(2);
        outputNeuron = new Neuron(3);

        learningrate = 0.1;

        // Fase 1: collezione dei dati
        String[] questions = {
                "Politician: Enrico Berlinguer (Left)",
                "Politician: Ronald Reagan (Right, Moderately Authoritarian)",
                "Politician: Benito Mussolini (Right, Authoritarian)",
                "Politician: Iosif Stalin (Far Left, Authoritarian)",
                "Politician: Matteo Renzi (Center-Right)",
                "Idea: Revolution sometimes is the only solution",
                "Idea: Healthcare should be privatized, at least partially",
                "Idea: The government should plan the economy centrally.",
                "Idea: A just war can exist, especially if it's to free other countries and turn them into a democracy",
                "Idea: Marijuana should be legalised",
                "Idea: There should be absolutely no gun control, and markets should be as free as people'"
        };

        double[][] inputs = {
                {0.18, 0.56},
                {0.92, 0.43},
                {0.99, 0.98},
                {0.00, 0.95},
                {0.57, 0.45},
                {0.15, 0.8},
                {0.72, 0.43},
                {0.35, 0.85},
                {0.95, 0.63},
                {0.32, 0.01},
                {0.97, 0.05}
        };

        double[] targets = new double[11];

        System.out.println("NEURAL NETWORK POLITICAL COMPASS TEST");
        System.out.println("Answer with a score from 1 to 10");

        for (int i = 0; i < 11; i++) {
            System.out.print((i+1) + ") " + questions[i] + " -> Score: ");
            double voto = scanner.nextDouble();
            voto = Math.max(1, Math.min(10, voto));
            targets[i] = voto / 10.0;
        }

        System.out.println("\nTraining Neural Network in progress...\n");

        //Avviamo il threading separato, per avere la progress bar mentre aggiusta i pesi
        int total_training_sessions = 8000;
        TrainingThread trainingThread = new TrainingThread(hidden1, hidden2, hidden3, outputNeuron,
                inputs, targets, learningrate, total_training_sessions);
        ProgressBar progressBar = new ProgressBar(trainingThread, total_training_sessions);

        // Avvia entrambi i thread
        trainingThread.start();
        progressBar.start();

        // Aspetta che il training finisca
        try {
            trainingThread.join();
            progressBar.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        //TRAINING COMPLETE; NOW BACK TO MAIN THREAD

        System.out.println("\n\nTraining completed!\n");

        // DATABASE
        String[] databaseNames = {"Barack Obama", "Deng Xiaoping", "Sergio Mattarella",
                "Winston Churchill", "Che Guevara", "Margaret Thatcher",
                "Karl Marx", "Javier Milei", "Lenin",
                "Abraham Lincoln", "Mao Zedong", "Giorgia Meloni",
                "Matteo Salvini", "Bernie Sanders", "Donald Trump",
                "Napoleon Bonaparte", "Rosa Luxemburg", "Martin Luther King",
                "Carlo Calenda", "Elly Schlein", "Silvio Berlusconi",
                "Muhammar Gheddafi", "Pier Paolo Pasolini",
                "Giuseppe Conte", "Pietro Cenciarelli", "Antonio Gramsci",
                "Ignazio La Russa", "Emmanuel Macron", "Emmanuel Kant",
                "Giulio Cesare", "Pedro Sanchez", "Benjamin Netanyahu",
                "Lula da Silva", "Aldo Moro", "Marco Pannella"
        };

        double[][] databaseCoordinates = {
                {0.6, 0.6}, {0.35, 0.75}, {0.5, 0.4},
                {0.8, 0.6}, {0.1, 0.7}, {0.9, 0.8},
                {0.0, 0.65}, {1.0, 0.1}, {0.1, 0.9},
                {0.5, 0.4}, {0.0, 0.9}, {0.85, 0.7},
                {0.8, 0.8}, {0.35, 0.4}, {0.9, 0.88},
                {0.5, 0.9}, {0.0, 0.5}, {0.3, 0.3},
                {0.6, 0.45}, {0.4, 0.4}, {0.8, 0.4},
                {0.4, 0.8}, {0.15, 0.25}, {0.35, 0.53},
                {0.2, 0.2}, {0.15, 0.7}, {0.75, 0.95},
                {0.6, 0.55}, {0.55, 0.25}, {0.6, 0.9},
                {0.3, 0.4}, {0.99, 0.9}, {0.2, 0.58},
                {0.48, 0.48}, {0.5, 0.1}
        };

        System.out.println("NEURAL NETWORK RESULTS");

        // Compute predictions
        double[] predictedScores = new double[databaseNames.length];

        for (int i = 0; i < databaseNames.length; i++) {
            forwarding(databaseCoordinates[i][0], databaseCoordinates[i][1]);
            predictedScores[i] = outputNeuron.output * 10.0;
        }

        // selection sort (descending). Take pos 0, check and swap until you find the max, move to pos 1 to find the 2nd max
        for (int i = 0; i < predictedScores.length - 1; i++) {
            for (int j = i + 1; j < predictedScores.length; j++) {
                if (predictedScores[j] > predictedScores[i]) {
                    //replace the score
                    double tempScore = predictedScores[i];
                    predictedScores[i] = predictedScores[j];
                    predictedScores[j] = tempScore;
                    //replace the name
                    String tempName = databaseNames[i];
                    databaseNames[i] = databaseNames[j];
                    databaseNames[j] = tempName;
                }
            }
        }

        // Print sorted results with emojis
        for (int i = 0; i < databaseNames.length; i++) {
            String icona = "- ";

            if (i == 0) icona = "🥇";
            else if (i == 1) icona = "🥈";
            else if (i == 2) icona = "🥉";
            else if (i == databaseNames.length - 1) icona = "🤬";
            else if (i == databaseNames.length - 2 || i == databaseNames.length - 3) icona = "😠";

            System.out.printf("%s %-20s -> Predicted score: %4.1f / 10%n",
                    icona, databaseNames[i], predictedScores[i]);
        }

        scanner.close();
    }
}