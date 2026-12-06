package com.tanvi.searchengine;
import java.util.List;
import java.util.Random;

public class Sorter
{
    private static final Random RANDOM= new Random();

    public static void sortByScoreDesc(List<SearchResult>list)
    {
        SearchResult[] arr=list.toArray(new SearchResult[0]);
        quickSort(arr,0,arr.length-1);
        for(int i=0;i<arr.length;i++)
        {
            list.set(i,arr[i]);
        }
    }

private static void quickSort(SearchResult[]a,int low,int high)
{
    if(low>=high) return;
    int p=low+RANDOM.nextInt(high-low+1);
    double pivot =a[p].getScore();
   int lt=low,i=low,gt=high;
   while(i<=gt)
   {
       double s= a[i].getScore();
       if(s>pivot)
       {
           swap(a,lt,i);
           lt++;
           i++;

       }
       else if(s<pivot)
       {
             swap(a,i,gt);
             gt--;
       }
       else
       {
           i++;
       }
   }
   quickSort(a,low,lt-1);
   quickSort(a,gt+1,high);
}
    private static void swap(SearchResult[] a, int i, int j)
    {
        SearchResult temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
}
