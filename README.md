# Mini Search Engine

A search engine for news articles, written in Java. It indexes the BBC News dataset
and returns ranked results, autocomplete suggestions, and cached repeat queries.
The core data structures are written from scratch; Java's standard library is used
only for file reading and simple storage.

## Features
- Full-text search with TF-IDF ranking
- Multi-word queries
- Autocomplete: `suggest gov`
- LRU cache for repeated queries
- 33 unit tests

## Data structures and why

| Component | Data structure | Why |

| Word -> articles | Custom hash map (chaining, resize at 0.75) | O(1) average lookup |
| Articles per word | Singly linked list (sorted by article id) | Cheap appends, easy two-pointer intersection |
| Autocomplete | Trie | Prefix lookup in O(L) |
| Ranking | Quick sort (random pivot, 3-way partition) | Fast on average, safe on duplicate scores |
| Query cache | Hash map + doubly linked list | O(1) get, put and eviction |

## How it works
1. Load the CSV and turn each row into a Document.
2. Tokenize: lowercase, strip punctuation, remove stopwords.
3. Build the inverted index: word -> list of (article id, count).
4. Rank with TF-IDF: score = tf x idf.
5. Sort results with quick sort.

## Complexity
| Operation | Time |

| Hash map get / put | O(1) average |
| Trie suggest | O(L + size of subtree) |
| LRU get / put | O(1) |
| Quick sort | O(n log n) average |

## Benchmarks
Index build: 300 ms for 2410 articles, 31482 unique words

1) Index vs linear scan (single-word lookup, avg per query)
   linear scan : 7295.90 us
   inverted idx: 0.088 us
   speedup     : 83326x   (checksum 2695693)

2) MyHashMap vs java.util.HashMap (200,000 string keys)
   put: mine 12 ms | java 10 ms
   get: mine 2 ms | java 7 ms   (checksum 39999800000)

3) Query pipeline with and without LRU cache (avg per query)
   no cache  : 13.26 us
   with cache: 0.23 us  (hit rate 98%)



## Run it
1. Download the BBC News dataset from Kaggle and save it as `data/bbc_news.csv`.
2. Open in IntelliJ (JDK 17) and run `Main`.
3. Run tests: `mvn test`.

## What I learned
Actually this is my first Data-structure project after learning it's all concepts. I learned how different Data-structures work for real-life tasks and how to implement them. I learned reason behind why that specific Data-structure is used for that particular task . And I also learned how to build whole search-engine for first time. 
