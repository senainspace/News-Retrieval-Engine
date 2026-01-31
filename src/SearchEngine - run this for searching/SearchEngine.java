package SearchEngine;

import PreProcessing.PreProcesser;

import java.util.Scanner;

import static HashMaps.HashMapCustom.CollisionType.DOUBLE_HASHING;
import static HashMaps.HashMapCustom.HashFunctionType.PAF;


public class SearchEngine {
    public static void main(String[] args) {

        // Hash Map Settings: PAF Hash Function and DOUBLE_HASHING Collision Handling
        PreProcesser preProcesser = new PreProcesser(101, 0.5, PAF, DOUBLE_HASHING);
        Scanner scanner = new Scanner(System.in);

        // --- 1. Load Data Resources ---
        PreProcesser.loadStopWords("src/Data/stop_words_en.txt");
        PreProcesser.loadDelimiters("src/Data/delimiters.txt");

        // --- 2. Load and Index Articles ---
        preProcesser.loadArticles("src/Data/CNN_Articels.csv");
        preProcesser.indexArticles();

        System.out.println("\n--- SEARCH ENGINE STARTED ---");
        System.out.println("   ");

        // --- 3. Interactive Menu Loop ---
        while(true){
            System.out.println("\n-------------------------------------");
            System.out.println("Please select an operation:");
            System.out.println("1. Article Search by ID");
            System.out.println("2. Article Search by Text/Keyword");
            System.out.println("3. Exit");
            System.out.print("Your choice (1/2/3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter Article ID (Alfanumeric): ");
                    String articleId = scanner.nextLine().trim();
                    if (!articleId.isEmpty()) {
                        preProcesser.getArticleByKey(articleId);
                    }
                    break;

                case "2":
                    System.out.print("Enter Search Query/Keywords: ");
                    String searchQuery = scanner.nextLine().trim();
                    if (!searchQuery.isEmpty()) {
                        preProcesser.searchArticles(searchQuery);
                    }
                    break;

                case "3":
                    System.out.println("Exiting program. Goodbye!");
                    return; // Terminates the program

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
                    break;
            }
        }
    }
}