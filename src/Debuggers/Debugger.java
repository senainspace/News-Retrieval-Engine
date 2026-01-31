package Debuggers;

import PreProcessing.PreProcesser;

import java.util.Scanner;

import static HashMaps.HashMapCustom.CollisionType.DOUBLE_HASHING;
import static HashMaps.HashMapCustom.HashFunctionType.PAF;


public class Debugger {
    public static void main(String[] args) {

        PreProcesserDebugger preProcesserDebugger = new PreProcesserDebugger(101, 0.5, PAF, DOUBLE_HASHING);
        Scanner scanner = new Scanner(System.in);


        PreProcesserDebugger.loadStopWords("src/Data/stop_words_en.txt");
        PreProcesser.loadDelimiters("src/Data/delimiters.txt");
        preProcesserDebugger.loadArticles("src/Data/CNN_Articels.csv");
        preProcesserDebugger.indexArticles();


        while(true) {
            System.out.print("Enter Search Query/Keywords: ");
            String searchQuery = scanner.nextLine().trim();
            if (!searchQuery.isEmpty()) {
                preProcesserDebugger.searchArticles(searchQuery);
            }
        }


        /*
        while(true) {
            System.out.print("Enter ID : ");
            String searchQuery = scanner.nextLine().trim();
            if (!searchQuery.isEmpty()) {
                preProcesserDebugger.indexParticularArticle(searchQuery);
            }
        }
        */


    }
}