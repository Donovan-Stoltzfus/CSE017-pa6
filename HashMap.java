import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
/**
	Class that implements a hashtable of Hashmap entries with two generic types
	K for key
	V for value
 */
public class HashMap <K, V> {
    private int numRehash;
	// data member: number of elements added to the hashmap
	private int size;
	// data member: load factor at which rehashing is required
	private double loadFactor;
	// data member: Array of linked lists
	private LinkedList<MapEntry<K,V>>[] hashTable;

	/**
		Default constructor
		Creates a hashmap with capacity 100 and load factor 0.9
        time complexity: O(1)
	 */
	public HashMap() {
		this(100, 0.9);
	}
	/**
		Constructor with one parameter
		Creates a hashmap with capacity c and default load factor 0.9
		@param c the capacity of the hashtable
        time complexity: O(logn)
	 */
	public HashMap(int c) {
		this(c, 0.9);
	}
	/**
		Constructor with two parameters
		@param c the capacity of the hashtable
		@param lf the load factor for the hashtable
        time complexity: O(logn)
	 */
	public HashMap(int c, double lf) {
        numRehash = 0;
		hashTable = new LinkedList[trimToPowerOf2(c)];
		loadFactor = lf;
		size = 0;
	}
    /**
		Method trimToPowerOf2 to create a hashtable with a size that is
		the closest power of two to c
		@param c the capacity intended for the hashtable
		@return the closet power of 2 to c 
        time complexity: O(logn)
	 */
	private int trimToPowerOf2(int c) {
		int capacity = 1;
		while (capacity < c)
			capacity  = capacity << 1; // * 2
		return capacity;
	}
	/**
		The hash function
		@param the hash code of the key
		@return a valid index in the hashtable
        time complexity: O(1)
	 */
    private int hash(int hashCode) {
		return hashCode & (hashTable.length-1);
	}
    /**
		Method to get the size of the hashtable
		@return the number of elements in the hashtable
        time complexity: O(1)
	 */
	public int size() { 
		return size;
	}
	/**
		Method to clear the hashtable
        time complexity: O(n)
	 */
	public void clear() { 
		size = 0;
		for(int i=0; i<hashTable.length; i++)
			if(hashTable[i] != null)
				hashTable[i].clear();
	}
	/**
		Method to check if the hashtable is empty
		@return true if the hashtable is empty, false otherwise
        time complexity: O(1)
	 */
	public boolean isEmpty() { 
		return (size == 0);
	}

	/**
		Search method
		@param key to be serached
		@return true if key was found, false otherwise
	 */
	public boolean containsKey(K key) {
		if(get(key) != null)
			return true;
		return false;
	}
    /**
		Method to get the value of a key
		@param key to be serached
		@return the value of the key if found, null otherwise
        time complexity: O(1)
	 */
	public V get(K key) {
		int HTIndex = hash(key.hashCode());
		if(hashTable[HTIndex] != null) {
			LinkedList<MapEntry<K,V>> ll = hashTable[HTIndex];
			for(MapEntry<K,V> entry: ll) {
				if(entry.getKey().equals(key))
					return entry.getValue();
			}
		}
		return null;
	}
    /**
		Method to remove a pair from the hashtable
		@param key to be searched and removed
		if the key is not found, the hashtable is unchanged
        time complexity: O(1)
	 */
	public void remove(K key) {
		int HTIndex = hash(key.hashCode());
		if (hashTable[HTIndex]!=null) { //key is in the hash map
			LinkedList<MapEntry<K,V>> ll = hashTable[HTIndex];
			for(MapEntry<K,V> entry: ll) {
				if(entry.getKey().equals(key)) {
					ll.remove(entry);
					size--;
					break;
				}
			}
		}		
	}
    /**
		Method to add a pair (key,value) to the hashtable
		@param key to be added
		@param value of the key to be added
		@return old value if the key was found or the new value if key was not found
        time complexity: O(1) on average, O(n) if rehashing is needed
	 */
    public V put(K key, V value) {
	    if (get(key) != null) { // The key is in the hash map
		    int HTIndex = hash(key.hashCode());
		    LinkedList<MapEntry<K,V>> ll;
            ll = hashTable[HTIndex];
		    for(MapEntry<K,V> entry: ll) { //O(1)
			    if(entry.getKey().equals(key)) {
                    V old = entry.getValue();
                    entry.setValue(value); 
                    return old;
			    }
		    }
        }
        // key not in the hash map - check load factor
        if(size >= hashTable.length * loadFactor)
		        rehash(); // O(n)
        int HTIndex = hash(key.hashCode());
        //create a new LL if empty
        if(hashTable[HTIndex] == null){
		    hashTable[HTIndex] = new LinkedList<>();
        }
        hashTable[HTIndex].add(new MapEntry<>(key, value));
        size++; 
        return value;
    }
   	/**
		Method to rehash the hashtable
    */
	private void rehash() {
        numRehash++;
		ArrayList<MapEntry<K,V>> list = toList(); // O(n)
		hashTable = new LinkedList[hashTable.length << 1];
		size = 0;
		for(MapEntry<K,V> entry: list) { // O(n)
			put(entry.getKey(), entry.getValue());
        }
		
	}
   	/**
		Method to return the pairs (key,value) stored in teh hashtable
		@return an array list with all the pairs (key,value)
        time complexity: O(n)
    */
	public ArrayList<MapEntry<K,V>> toList(){
		ArrayList<MapEntry<K,V>> list = new ArrayList<>();
		for(int i=0; i< hashTable.length; i++) { //O(n)
			if(hashTable[i]!= null) {
				LinkedList<MapEntry<K,V>> ll = hashTable[i];
				for(MapEntry<K,V> entry: ll)
					list.add(entry);
			}
		} return list;
	}
    /**
		toString method
		@return formatted string with all the pairs (key,value) in the hashtable
        time complexity: O(n)
	 */
	public String toString() {
		String out = "[";
		for(int i=0; i<hashTable.length; i++) {
			if(hashTable[i]!=null) {
				for(MapEntry<K,V> entry: hashTable[i])
					out += entry.toString();
				out += "\n";
			}
		}
		out += "]"; return out;
	}

	/**
	 * Method to search for a value in the hashTable
	 * @param value being searched in the hash table
	 * @return true if value was found, false otherwise
	 * O(n)
	 */
	public boolean containsValue(V value){
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				for (MapEntry<K, V> entry : ll) {
					if (entry.getValue().equals(value)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * Method to return the list of keys in a list
	 * @return a list of the keys in the hash table
	 * O(n)
	 */
	public List<K> keySet(){
		List<K> keys = new ArrayList<>();
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				for (MapEntry<K, V> entry : ll) {
					keys.add(entry.getKey());
				}
			}
		}
		return keys;
	}

	/**
	 * Method to return the values in a list
	 * @return a list of the values in the hash table
	 * O(n)
	 */
	public List<V> values(){
		List<V> values = new ArrayList<>();
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				for (MapEntry<K, V> entry : ll) {
					values.add(entry.getValue());
				}
			}
		}
		return values;
	}

	/**
	 * Method to get the average length of the buckets
	 * @return the average size of the buckets of the hash table
	 * O(k) where k is the number of buckets in the hashmap
	 */
	public int getAverageChainLength(){
		int total = 0;
		int numBuckets = 0;
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				total += ll.size();
				numBuckets++;
			}
		}
		return total / numBuckets;
	}

	/**
	 * Method to get the size of the longest bucket
	 * @return the maximum size of the buckets of the hash table
	 * O(k) where k is the number of buckets in the hashmap
	 */
	public int getLongestChainLength(){
		int maxLength = 0;
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				int bucketLength = ll.size();
				if (bucketLength > maxLength) {
					maxLength = bucketLength;
				}
			}
		}
		return maxLength;
	}

	/**
	 * Method to get the distribution of the data in the hashtable
	 * @return an array where the element at index i is the number of buckets with size i
	 * O(k) where k is the number of buckets in the hashmap
	 */
	public int[] getDistribution(){
		if (size == 0) {
			return null;
		}
		ArrayList<Integer> sizes = new ArrayList<>();
		int maxSize = 0;
		for (LinkedList<MapEntry<K, V>> ll : hashTable) {
			if (ll != null) {
				int nextSize = ll.size();
				sizes.add(nextSize);
				if (nextSize > maxSize) {
					maxSize = nextSize;
				}
			} else {
				sizes.add(0);
			}
		}
		int[] distribution = new int[maxSize + 1];
		for (Integer size : sizes) {
			distribution[size]++;
		}
		return distribution;
	}
    /**
     * Method to print the hashmap performance results
     * size, capacity, number of rehash operations, average chain length, longest chain
	 * O(k) where k is the number of buckets in the hashmap
     */
    public void printStatistics(){
        System.out.printf("%-10d\t%-10d\t%-10.2f\t%-12d\t%-15d\t%-10d\n", 
             size, hashTable.length, (double)size/hashTable.length, numRehash, getAverageChainLength(), getLongestChainLength());
    }
}