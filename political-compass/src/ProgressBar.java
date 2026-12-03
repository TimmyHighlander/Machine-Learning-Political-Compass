public class ProgressBar extends Thread {
    private TrainingThread trainingThread;
    private int totalEpochs;

    public ProgressBar(TrainingThread trainingThread, int totalEpochs) {
        this.trainingThread = trainingThread;
        this.totalEpochs = totalEpochs;
    }

    @Override
    public void run() {
        while (this.trainingThread.isTraining()) {
            int percentage = this.trainingThread.getCurrentEpoch() * 100 / this.totalEpochs;
            System.out.print("\rProgresso: " + percentage + "%");
            try {
                Thread.sleep(200);
            }
            catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("\rProgresso: 100% - Completato!");
    }
}