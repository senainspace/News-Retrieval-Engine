package PerformanceTesting;

import PreProcessing.PreProcesser;
import HashMaps.HashMapCustom;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import static HashMaps.HashMapCustom.CollisionType.LINEAR_PROBING;
import static HashMaps.HashMapCustom.CollisionType.DOUBLE_HASHING;

import static HashMaps.HashMapCustom.HashFunctionType.SSF;
import static HashMaps.HashMapCustom.HashFunctionType.PAF;


public class PerformanceTesting {
    public static void main(String[] args) throws FileNotFoundException {

        int initialCapacity = 101;
        double[] loadFactors = {0.5, 0.8};
        HashMaps.HashMapCustom.HashFunctionType[] hashFunctions = {PAF, SSF};
        HashMaps.HashMapCustom.CollisionType[] collisions = {LINEAR_PROBING, DOUBLE_HASHING};

        for (double lf : loadFactors) {
            for (HashMaps.HashMapCustom.HashFunctionType hash : hashFunctions) {
                for (HashMaps.HashMapCustom.CollisionType collision : collisions) {

                    System.out.println("--- Testing combination ---");

                    String results = PerformanceTestingResults(initialCapacity, lf, hash, collision);
                    System.out.println(results);
                    System.out.println("---------------------------\n");
                }
            }
        }
    }

    public static String PerformanceTestingResults(int initialCapacity, double loadFactor,
                                                   HashMapCustom.HashFunctionType hashFunctionType, HashMapCustom.CollisionType collisionType)
                                            throws FileNotFoundException {

        PreProcesserPerformanceTesting preProcesser = new PreProcesserPerformanceTesting(initialCapacity, loadFactor, hashFunctionType, collisionType);
        Scanner scanner = new Scanner(System.in);

        preProcesser.loadStopWords("src/Data/stop_words_en.txt");
        preProcesser.loadDelimiters("src/Data/delimiters.txt");
        long collisionCount = preProcesser.loadArticles("src/Data/CNN_Articels.csv");
        long indexTime = preProcesser.indexArticles();


        File file = new File("src/Data/search.txt");
        Scanner scan = new Scanner(file);

        long searchTimeCount=0;
        int wordCount=0;
        while (scan.hasNextLine()) {
            String line = scan.nextLine();
            searchTimeCount += preProcesser.searchArticles(line);
            wordCount++;
        }
        double searchTime = searchTimeCount/wordCount;

        preProcesser.searchArticles("src/Data/search.txt");

        String result = "Load Factor (alpha): " + loadFactor + "\n" +
                        "Hash Function: " + hashFunctionType + "\n" +
                        "Collision Handling: " + collisionType + "\n" +
                        "Collision Count: " + collisionCount + "\n" +
                        "Indexing Time: " + indexTime + "ms\n" +
                        "Average Search Time: " + searchTime + "ms";

        return result;
    }
}