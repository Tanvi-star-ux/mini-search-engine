package com.tanvi.searchengine;

public class PostingList
{
    public static class Node
{
   public final int docId;
   public int count;
   public Node next;
   Node(int docId)
   {
       this.docId=docId;
       this.count=1;
   }
}
private Node head;
    private Node tail;
    private int size;
    private int totalCount;
    public void add(int docId)
    {  totalCount++;
        if(tail!=null && tail.docId==docId)
        {
            tail.count++;

        }
        else
        {
           Node temp=new Node(docId);
           if(head==null)
           {
               head= temp;

           }
           else{
               tail.next= temp;

           }
           tail= temp;
           size++;

        }
    }
    public Node gethead(){return head;}
    public int size(){return size;}
    public int getTotalCount() { return totalCount; }
}
