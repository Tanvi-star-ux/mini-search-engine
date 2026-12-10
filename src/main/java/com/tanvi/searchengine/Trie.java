package com.tanvi.searchengine;
import java.util.ArrayList;
import java.util.List;


public class Trie
{
    private static class TrieNode
    {
        TrieNode[] child=new TrieNode[36];
        boolean isEnd;
        int freq;

    }
    public static class Suggestion
    {
        public final String word;
        public final int freq;
        Suggestion(String word,int freq)
        {
            this.word=word;
            this.freq=freq;

        }
    }
    private final TrieNode root=new TrieNode();
    private static int slot(char c )
    {
        if(c>='a'&& c<='z') return c-'a';
        if(c>='0'&&c<='9') return 26+(c-'0');
        return -1;

    }
private static char charOf(int slot)
{
    return slot<26?(char)('a'+slot):(char)('0'+slot-26);

}
public void insert (String word , int freq)
{
    for(char c:word.toCharArray())
    {
        if (slot(c) < 0) return;
    }
    TrieNode cur = root;
    for (char c : word.toCharArray()) {
        int s = slot(c);
        if (cur.child[s] == null) cur.child[s] = new TrieNode();
        cur = cur.child[s];
    }
    cur.isEnd = true;
    cur.freq = freq;
}
    public List<Suggestion> suggest(String prefix, int k) {
        List<Suggestion> top = new ArrayList<>();
        String p = prefix.toLowerCase();
        TrieNode node = root;
        for (char c : p.toCharArray()) {
            int s = slot(c);
            if (s < 0) return top;
            node = node.child[s];
            if (node == null) return top;          // no word has this prefix
        }
        collect(node, new StringBuilder(p), top, k);
        return top;
    }
    private void collect(TrieNode node, StringBuilder path, List<Suggestion> top, int k) {
        if (node.isEnd) {
            offer(top, new Suggestion(path.toString(), node.freq), k);
        }
        for (int i = 0; i < 36; i++) {
            if (node.child[i] != null) {
                path.append(charOf(i));
                collect(node.child[i], path, top, k);
                path.deleteCharAt(path.length() - 1);   // go back up
            }
        }
    }
    private void offer(List<Suggestion> top, Suggestion s, int k) {
        int pos = top.size();
        while (pos > 0 && top.get(pos - 1).freq < s.freq) pos--;
        if (pos >= k) return;                       // not good enough for the top k
        top.add(pos, s);
        if (top.size() > k) top.remove(top.size() - 1);
    }
}
