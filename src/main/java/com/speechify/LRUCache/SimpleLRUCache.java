package com.speechify.LRUCache;

import java.util.* ; 

class SimpleLRUCache<T> implements LRUCache<T> {
    private final int cap; 
    private final LinkedHashMap<String,T> map ; 

    SimpleLRUCache(int cap){
        if(cap<=0) throw new IllegalArgumentException("cap shuld be > 0 ") ; 
        this.cap = cap ;
        this.map = new LinkedHashMap<String,T>(16,0.75f,true) {
            protected boolean removeEldestEntry(Map.Entry<String,T> eldest){
                return size() > SimpleLRUCache.this.cap; 
            }
        };
    }

    public T get(String key){
        if(key==null) return null;
        return map.get(key);
    }

    public void set(String key , T value){
        if(key==null) throw new IllegalArgumentException("key is null") ; 
        map.put(key,value) ;  
    }
}
