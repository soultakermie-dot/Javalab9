import task1.Task1_BankTest;
import task2.Task2_ProducerConsumerTest;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("  Лабораторна робота - Паралельні алгоритми");
        System.out.println("========================================");
        System.out.println();
        System.out.println("Виберіть завдання для виконання:");
        System.out.println("1. Task 1: Переказ коштів (Bank transfer)");
        System.out.println("2. Task 2: Producer-Consumer з кільцевими буферами");
        System.out.println("0. Вихід");
        System.out.print("Ваш вибір: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch (choice) {
            case 1:
                System.out.println("\n=== Запуск Task 1 ===\n");
                Task1_BankTest.main(args);
                break;
            case 2:
                System.out.println("\n=== Запуск Task 2 ===\n");
                Task2_ProducerConsumerTest.main(args);
                break;
            case 0:
                System.out.println("До побачення!");
                break;
            default:
                System.out.println("Невірний вибір!");
        }
        
        scanner.close();
    }
}
