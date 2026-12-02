package com.tanvi.searchengine;

public class Document
{
    private final int id;
    private final String title;
    private final String text;
    private final String tag ;
    public Document(int id,String title,String text,String tag)
    {
        this.id=id;
        this.title=title;
        this.text=text;
        this.tag=tag;
    }
    public int getId(){return id;}
    public String getTitle(){return title;}
    public String getText(){return text;}
    public String getTag(){return tag;}
}
