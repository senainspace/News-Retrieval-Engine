package Debuggers;

import PreProcessing.Article;
import HashMaps.HashMapCustom;
import PreProcessing.Entry;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.regex.*;
import java.util.Locale;



public class PreProcesserDebugger {

    private static HashMapCustom<String, Article> articleMap;
    private static HashMapCustom<String, Integer> wordFrequencyMap;
    private static HashSet<String> stopWords;
    private static String delimitersRegex;
    private static HashMapCustom<String, HashMapCustom<String, Integer>> indexMap;



    public PreProcesserDebugger(int initialCapacity, double loadFactor,
                        HashMapCustom.HashFunctionType hashFunctionType, HashMapCustom.CollisionType collisionType)  {

        this.articleMap = new HashMapCustom<>(initialCapacity, loadFactor, hashFunctionType, collisionType);
        this.wordFrequencyMap = new HashMapCustom<>();
        this.stopWords = new HashSet<>();
        this.delimitersRegex = " ";
        this.indexMap = new HashMapCustom<>();

    }

    public static Article getArticleByKey(String key) {
        if (key == null || articleMap == null) {
            return null;
        }
        return articleMap.get(key);
    }

    public static void loadStopWords(String filename) {
        try {
            Scanner scanner = new Scanner(new File(filename));
            while (scanner.hasNext()) {
                stopWords.add(scanner.next().toLowerCase());
            }
            scanner.close();
            System.out.println("Success: " + filename + " uploaded. Total of " + stopWords.size() + " stop words.");
        } catch (FileNotFoundException e) {
            System.err.println("ERROR: " + filename + " can't be reached.");
        }
    }

    public static void loadDelimiters(String filename) {
        StringBuilder allDelimiters = new StringBuilder();
        try {
            Scanner scanner = new Scanner(new File(filename));
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();

                if (line.isEmpty() || line.startsWith("//")) continue;

                line = line.split("//")[0].trim();

                line = line.replace("\"", "")
                        .replace("+", "")
                        .replace(";", "")
                        .replace("String DELIMITERS =", "")

                        .replace("String[] splitted = text.split(DELIMITERS)", "")
                        .trim();

                allDelimiters.append(line);
            }
            scanner.close();

            delimitersRegex = "[" + allDelimiters.toString().replace("[", "").replace("]", "") + "]";
            System.out.println("Success: " + filename + " uploaded. Regex: " + delimitersRegex);
        } catch (FileNotFoundException e) {
            System.err.println("ERROR: " + filename + " can't be reached.");
        }
    }

    public static long loadArticles(String filename) {
        String csvSplitRegex = ",(?=([^\"]*\"[^\"]*\")*[^\"]*$)";
        int linesRead = 0;
        int articleCount = 0;

        try (Scanner fileScanner = new Scanner(new File(filename), "UTF-8")) {
            if (fileScanner.hasNextLine()) fileScanner.nextLine(); // header

            String line = "";
            while (fileScanner.hasNextLine()) {
                line = fileScanner.nextLine();
                linesRead++;
                String[] columns = line.split(csvSplitRegex, -1); // -1 to keep trailing empty cols

                if (columns.length < 8) {
                    System.err.println("Skipped line " + linesRead + ": expected >=8 columns but got " + columns.length);
                    continue;
                }

                String id = stripQuotes(columns[0].trim());
                String firstTopic = columns[3].trim();
                String secondTopic = columns[4].trim();

                String headline = columns[6].trim();

                if((!headline.isEmpty())&&(headline.charAt(0)=='"')){
                    headline = headline.substring(1, headline.length() - 1);
                }

                String description = columns[7].trim();

                if((!description.isEmpty())&&(description.charAt(0)=='"')){
                    description = description.substring(1, description.length() - 1);
                }

                String keywords = columns[8].trim().replace(headline, " ");

                if((!keywords.isEmpty())&&(keywords.charAt(0)=='"')){
                    keywords = keywords.substring(1, keywords.length() - 1);
                }

                String second_headline = columns[9].trim();

                if((!second_headline.isEmpty())&&(second_headline.charAt(0)=='"')){
                    second_headline = second_headline.substring(1, second_headline.length() - 1);
                }

                String content = columns[10].trim();

                if((!content.isEmpty())&&(content.charAt(0)=='"')){
                    content = content.substring(1, content.length() - 1);
                }


                Article article = new Article(id, headline, content, keywords, description, second_headline, firstTopic, secondTopic);
                articleMap.put(id, article);
                articleCount++;

            }

            System.out.println("Success: " + filename + " uploaded. Total of " + articleCount + " articles added.");
        } catch (FileNotFoundException e) {
            System.err.println("ERROR: " + filename + " can't be reached.");
        }

        return articleMap.getCollisionCount();
    }

    private static String stripQuotes(String s) {
        if (s == null) return null;
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1);
        }
        return s.replace("\"\"", "\"");
    }

    public static long indexArticles() {
        System.out.println("---Indexing---");

        long start = System.nanoTime();
        int totalNewWords = 0;
        int indexedArticles = 0;

        for (Entry<String, Article> entry : articleMap.entrySet()) {
            if (entry == null || entry.getKey() == null) continue;
            String articleId = entry.getKey();

            long timeTaken = indexParticularArticle(articleId); // Tek article için indeksleme
            // Eğer istersen buradan per-article süreleri veya toplam kelime sayısı toplayabilirsin
            // Örneğin totalNewWords += ...; ama indexParticularArticle şu an sadece süre dönüyor
            indexedArticles++;

        }

        long end = System.nanoTime();
        long millis = (end - start) / 1000000;

        System.out.println("All articles indexed in " + (double)(millis / 1000) + " seconds.");
        System.out.println(indexedArticles + " articles indexed.");
        System.out.println("---Indexing Complete---");

        return millis;
    }

    public static long indexParticularArticle(String Id) {
        System.out.println("--- Indexing Article " + Id + " ---");

        Article article = articleMap.get(Id);
        if (article == null) {
            System.out.println("Article not found for ID: " + Id);
            return 0;
        }

        long start = System.nanoTime();
        int indexedCount = 0;

        String content = article.getContent();
        if (content == null || content.isEmpty()) {
            System.out.println("Article content is empty.");
            return 0;
        }

        // Temizlik ve kelime ayırma
        String cleanedContent = content
                .replaceAll("([a-z])([A-Z])", "$1 $2") // camelCase veya bitişik büyük harfleri ayır
                .replaceAll("[^\\p{L}]+", " ")         // harf olmayanları boşlukla değiştir
                .replaceAll("\\s+", " ")               // fazla boşlukları tek boşluğa indir
                .trim()
                .toLowerCase();

        cleanedContent = cleanedContent.replaceAll("ı", "i");

        System.out. println("-----------------------------------------------------------------------------");
        System.out.println(cleanedContent);
        System.out. println("-----------------------------------------------------------------------------");

        String[] words = cleanedContent.split("\\s+");
        int indexedByArticle = 0;

        for (String word : words) {
            word = word.trim();
            if (word.isEmpty() || stopWords.contains(word)) continue;

            // Kelime frekansını artır
            wordFrequencyMap.put(word, wordFrequencyMap.getOrDefault(word, 0) + 1);

            // Article bazlı index map
            HashMapCustom<String, Integer> perDocMap = indexMap.get(word);

            System.out.println(word);

            if (perDocMap == null) {
                perDocMap = new HashMapCustom<>();
                indexMap.put(word, perDocMap);
                indexedCount++; // Toplam yeni kelime sayısı
            }

            // Bu article'da kelime sayısını artır
            perDocMap.put(Id, perDocMap.getOrDefault(Id, 0) + 1);

            indexedByArticle++;
        }

        System.out. println("-----------------------------------------------------------------------------");


        long end = System.nanoTime();
        long millis = (end - start) / 1_000_000;

        System.out.println("Success: Indexed " + indexedByArticle +
                " words for this article. Total new words: " + indexedCount +
                " in " + (millis / 1000.0) + " seconds.");
        System.out.println("---Indexing Complete---");

        return millis;
    }



    public static long searchArticles(String searchQuery) {

        long start = System.nanoTime();

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            System.out.println("No word found for given search query");
            return (System.nanoTime() - start) / 1000000;
        }

        String normalizedQuery = normalizeText(searchQuery);
        if (normalizedQuery.isEmpty()) {
            System.out.println("No valid query.");
            return (System.nanoTime() - start) / 1000000;
        }

        String[] terms = normalizedQuery.split("\\s+");

        List<String> queryTerms = new ArrayList<>();
        for (String t : terms) {
            if (!stopWords.contains(t))
                queryTerms.add(t);
        }

        if (queryTerms.isEmpty()) {
            System.out.println("Query contains only stopwords.");
            return (System.nanoTime() - start) / 1000000;
        }

        HashMapCustom<String, Integer> articleScores = new HashMapCustom<>();
        HashMap<String, HashMap<String, Integer>> frequencyTable = new HashMap<>();

        // Weight constants
        int headerWeight = 91;
        int descriptionWeight = 19;
        int keywordWeight = 33;
        int contentWeight = 17;

        for (String term : queryTerms) {

            HashMapCustom<String, Integer> posting = indexMap.get(term);
            if (posting == null) continue;

            for (Entry<String, Integer> e : posting.entrySet()) {

                String articleId = e.getKey();
                int bodyFreq = e.getValue(); // body frequency from index

                Article article = getArticleByKey(articleId);
                if (article == null) continue;

                String headline = article.getHeadline();
                String description = article.getDescription();
                String keywords = article.getKeywords();
                String content = article.getContent();

                // Count real occurrences in each field
                int headlineCount = countOccurrences(headline, term);
                int descriptionCount = countOccurrences(description, term);
                int keywordCount = countOccurrences(keywords, term);
                int contentCount = countOccurrences(content, term);

                // Weighted score
                int weightedScore =
                        bodyFreq +
                                contentCount * contentWeight +
                                headlineCount * headerWeight +
                                descriptionCount * descriptionWeight +
                                keywordCount * keywordWeight;

                // Update total score
                articleScores.put(articleId,
                        articleScores.getOrDefault(articleId, 0) + weightedScore);

                // Update frequency table
                frequencyTable.putIfAbsent(articleId, new HashMap<>());
                frequencyTable.get(articleId).put(term,
                        frequencyTable.get(articleId).getOrDefault(term, 0) + weightedScore);
            }
        }

        if (articleScores.isEmpty()) {
            return (System.nanoTime() - start) / 1000000;
        }

        // Sort by score descending
        List<Entry<String, Integer>> sorted =
                new ArrayList<>(articleScores.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        // Frequency Table Output
        System.out.println("\n--- TERM FREQUENCY TABLE ---");
        System.out.print("ArticleID");
        for (String term : queryTerms) System.out.print("\t" + term);
        System.out.println();

        for (Entry<String, Integer> e : sorted) {
            String id = e.getKey();
            System.out.print(id);

            for (String term : queryTerms) {
                int f = frequencyTable.get(id).getOrDefault(term, 0);
                System.out.print("\t" + f);
            }
            System.out.println();
        }

        System.out.println("\n--- TOP 10 RESULTS ---");
        int count = 0;

        for (Entry<String, Integer> e : sorted) {
            if (count >= 10) break;

            String articleId = e.getKey();
            int score = e.getValue();

            Article a = articleMap.get(articleId);
            if (a == null) continue;

            System.out.println("[" + score + " pts] " + a.getHeadline());
            count++;
        }

        long millis = (System.nanoTime() - start) / 1000000;
        System.out.println("\nTotal matching articles: " + sorted.size());

        return millis;
    }

    public static String normalizeText(String text) {
        if (text == null) return "";

        text = text.toLowerCase(Locale.ROOT); // Locale.ROOT = İngilizce uyumlu

        text = text.replaceAll("[^a-z0-9\\s-]", " ");

        text = text.replaceAll("\\s+", " ").trim();

        return text;
    }


    private static int countOccurrences(String text, String term) {
        if (text == null || term == null) return 0;
        Pattern p = Pattern.compile("\\b" + Pattern.quote(term.toLowerCase()) + "\\b");
        Matcher m = p.matcher(text.toLowerCase());
        int count = 0;
        while (m.find()) count++;
        return count;
    }
}