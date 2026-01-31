package PreProcessing;

public class Article {

    private String id; // IDs are alphanumeric so they become strings
    private String headline;
    private String content;
    private String summary;
    private String keywords;
    private String description;
    private String secondHeadline;
    private String firstTopic;
    private String secondTopic;


    // Constructor Method
    public Article(String id, String headline, String content, String keywords, String description, String secondHeadline, String firstTopic, String secondTopic) {
        this.id = id;
        this.headline = headline;
        this.content = content;
        this.keywords = keywords;
        this.description = description;
        this.secondHeadline = secondHeadline;
        this.firstTopic = firstTopic;
        this.secondTopic = secondTopic;
    }

    // Getters
    public String getId() { return id; }
    public String getHeadline() { return headline; }
    public String getContent() { return content; }
    public String getDescription(){ return description; }
    public String getKeywords() { return keywords; }
    public String getSecondHeadline() {return secondHeadline;}
    public String getFirstTopic() {return firstTopic;}
    public String getSecondTopic() {return secondTopic;}

    @Override
    public String toString() {
        return "PreProcessing.Article [ID=" + getId() + ", Headline='" + getHeadline() + "']";
    }
}