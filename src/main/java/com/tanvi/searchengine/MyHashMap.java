package com.tanvi.searchengine;

public class MyHashMap<k,v>
{
    private static class Node<k,v>
    {
        final k key;
        v value;
        Node<k,v> next;
        Node(k key,v value,Node<k,v> next)
        {
            this.key=key;
            this.value=value;
            this.next=next;
        }

    }
    private static final Double Load_factor=0.75;
    private Node<k,v>[]buket;
    private int size;
    @SuppressWarnings("Unchecked")
    public MyHashMap()
    {
        buket=(Node<k,v>[]) new Node[16];
        size= 0;

    }
public int size()
{
    return size;

}
private int indexFor(k key,int capacity)
{
    return (key.hashCode() & 0x7fffffff) % capacity;
}
public v get(k key)
{
    int idx = indexFor(key,buket.length);
    Node<k,v>cur=buket[idx];
    while(cur!=null)
    {
        if(cur.key.equals(key))
        {
            return cur.value;

        }
        cur=cur.next;

    }
    return null;


}
public boolean containskey(k key)
{
        int idx=indexFor(key, buket.length);
        Node<k,v>cur=buket[idx];
        while(cur!=null)
        {
            if(cur.key.equals(key))
            {
                return true;

            }
            cur=cur.next;

        }
        return false;

}
public void put(k key,v value)
{
    int idx =indexFor(key,buket.length);
    Node<k,v>cur=buket[idx];
    while(cur!=null)
    {
        if(cur.key.equals(key))
        {
            cur.value=value;
            return;
        }
        cur=cur.next;

    }
    buket[idx]=new Node<>(key,value,buket[idx]);
    size++;
    if((double)size/buket.length > Load_factor)
    {
        resize();
    }
}
@SuppressWarnings("unchecked")
    private void resize()
{
    Node<k,v>[] old=buket;
    Node<k,v>[] newbuket = (Node<k,v>[]) new Node[old.length*2];
    for(Node<k,v> head : old)
    {
        Node<k,v> cur=head;
        while(cur!=null)
        {
            Node<k,v> next=cur.next;
            int idx = indexFor(cur.key,newbuket.length);
            cur.next=newbuket[idx];
            newbuket[idx]=cur;
            cur=next;

        }
    }
buket=newbuket;
}

public v remove(k key)
{
   int idx=indexFor(key,buket.length);
   Node<k,v>cur = buket[idx];
   Node<k,v> prev=null;
   while(cur!=null)
   {
       if(cur.key.equals(key))
       {
           if(prev==null)
           {
               buket[idx]=cur.next;

           }
           else {
               prev.next=cur.next;

           }
           size --;
           return cur.value;

       }
       prev=cur;
       cur=cur.next;

   }
   return null;

}

}
