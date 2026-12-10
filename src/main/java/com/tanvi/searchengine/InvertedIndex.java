package com.tanvi.searchengine;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class InvertedIndex
{
    private final MyHashMap<String, PostingList> index=new MyHashMap<>();
    private int[] doclength;
    private int totaldoc;
    private final List<String> vocabulary = new ArrayList<>();

    public void build (List<Document>docs)
    {
        totaldoc=docs.size();
        doclength=new int[totaldoc];
        for(Document doc: docs)
        {
            List<String> token=Tokenizer.tokenize(doc.getText());
            doclength[doc.getId()]=token.size();

            for(String word:token)
            {
                PostingList list=index.get(word);
                if(list==null)
                {
                    list= new PostingList();
                    index.put(word,list);
                    vocabulary.add(word);
                }
                list.add(doc.getId());
            }
        }
    }

    public PostingList search(String word)
    {
        return index.get(word.toLowerCase());

    }
public List<Integer> searchAnd(List<String>word)
{
    List<Integer> result = new ArrayList<>();
    if(word.isEmpty()) return result;
    PostingList first = search(word.get(0));
    if(first==null) return result ;
    for(PostingList.Node n=first.gethead();n !=null;n=n.next)
    {
        result.add(n.docId);
    }
for(int i=1;i<word.size();i++)
{
    PostingList next=search(word.get(i));
    if(next==null)return new ArrayList<>();
    result = intersect(result,next);
    if(result.isEmpty()) return result;

}
return result;

}
private List<Integer>intersect(List<Integer>ids,PostingList list)
{
    List<Integer>out=new ArrayList<>();
    int i=0;
    PostingList.Node node = list.gethead();
    while (i < ids.size() && node != null) {
        int a = ids.get(i);
        if (a == node.docId) {
            out.add(a);
            i++;
            node = node.next;
        } else if (a < node.docId) {
            i++;
        } else {
            node = node.next;
        }
    }
    return out;
}
    public int getTotalDocs() { return totaldoc; }
    public int getDocLength(int docId) { return doclength[docId]; }
    public List<String> getVocabulary() { return vocabulary; }
}
