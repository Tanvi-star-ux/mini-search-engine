package com.tanvi.searchengine;

public class SearchResult
{
    private final int docId;
    private final double score;
    public SearchResult(int docId,double score)
    {
        this.docId=docId;
        this.score=score;

    }
    public int getDocId()
    {return docId;}
    public double getScore()
    {return score;}

}
