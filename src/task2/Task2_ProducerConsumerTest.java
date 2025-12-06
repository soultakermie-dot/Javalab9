package task2;

public class Task2_ProducerConsumerTest {
    private static final int BUFFER_CAPACITY = 50;
    private static final int NUM_PRODUCERS = 5;
    private static final int NUM_TRANSLATORS = 2;
    private static final int NUM_MESSAGES_TO_READ = 100;
    
    public static void main(String[] args) {
        System.out.println("=== Тестування Producer-Consumer з кільцевими буферами ===");
        System.out.println("Кількість генераторів: " + NUM_PRODUCERS);
        System.out.println("Кількість перекладачів: " + NUM_TRANSLATORS);
        System.out.println("Кількість повідомлень для читання: " + NUM_MESSAGES_TO_READ);
        System.out.println();
        
        Task2_RingBuffer firstBuffer = new Task2_RingBuffer(BUFFER_CAPACITY);
        Task2_RingBuffer secondBuffer = new Task2_RingBuffer(BUFFER_CAPACITY);
        
        Thread[] producers = new Thread[NUM_PRODUCERS];
        for (int i = 0; i < NUM_PRODUCERS; i++) {
            final int producerId = i + 1;
            producers[i] = new Thread(() -> {
                int messageNumber = 1;
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        String message = "Потік No " + producerId + " згенерував повідомлення " + messageNumber;
                        firstBuffer.put(message);
                        messageNumber++;
                        
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            producers[i].setDaemon(true);
            producers[i].start();
        }
        
        Thread[] translators = new Thread[NUM_TRANSLATORS];
        for (int i = 0; i < NUM_TRANSLATORS; i++) {
            final int translatorId = i + 1;
            translators[i] = new Thread(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        String originalMessage = firstBuffer.take();
                        
                        String translatedMessage = "Потік No " + translatorId + " переклав повідомлення " + 
                                extractMessageNumber(originalMessage);
                        
                        secondBuffer.put(translatedMessage);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            translators[i].setDaemon(true);
            translators[i].start();
        }
        
        System.out.println("Початок читання повідомлень з другого буфера...");
        System.out.println();
        
        int messagesRead = 0;
        while (messagesRead < NUM_MESSAGES_TO_READ) {
            try {
                String message = secondBuffer.take();
                System.out.println((messagesRead + 1) + ". " + message);
                messagesRead++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Перервано читання повідомлень");
                break;
            }
        }
        
        System.out.println();
        System.out.println("Прочитано " + messagesRead + " повідомлень");
        System.out.println("Програма завершується...");
        
        for (Thread producer : producers) {
            producer.interrupt();
        }
        for (Thread translator : translators) {
            translator.interrupt();
        }
    }
    
    private static String extractMessageNumber(String message) {
        String[] parts = message.split(" ");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (parts[i].matches("\\d+")) {
                return parts[i];
            }
        }
        return "?";
    }
}

