/*
5. The moviesByID hashmap is somewhat evenly spread out, but the other two, moviesByGenre and moviesByRating, are heavily concentrated in
just a few buckets, which is pretty bad for efficiency. In moviesByRating, virtually all the entries ended up in bucket zero, which makes
it not much better than a linked list for runtime efficiency. This probably means the hash code process needs to be improved to randomize
the bucket indexes more evenly for different keys. 
*/

/*
6. increasing the load factor made a slight difference for moviesByID and moviesByGenre, decreasing their longest chain size and rehash
count, but made no difference for moviesByRating, which still has inefficient long chains of concentrated entries, probably indicating a
better hash function is needed to randomize things more evenly
*/
import java.util.List;
public class Test{
    public static void main(String[] args){
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 1: (HashMap methods: containsKey, containsValue, keySet, values, put, remove)");
        HashMap<String, Integer> hm = new HashMap<>(8, 0.75);
        String[] fruits = {"apple", "banana", "cherry", "grape", "kiwi", "lemon", "mango", "orange", "peach", "pear"};
        for(int i=0; i<fruits.length; i++){
            hm.put(fruits[i], i+1);
        }
        System.out.println("Size: " + hm.size());
        System.out.println("containsKey(\"mango\"): " + hm.containsKey("mango"));
        System.out.println("containsKey(\"plum\"): " + hm.containsKey("plum"));
        System.out.println("containsValue(3): " + hm.containsValue(3));
        System.out.println("containsValue(42): " + hm.containsValue(42));
        System.out.println("keySet: " + hm.keySet());
        System.out.println("values: " + hm.values());
        System.out.println("put(\"apple\", 100) returned: " + hm.put("apple", 100));
        System.out.println("get(\"apple\"): " + hm.get("apple"));
        hm.remove("banana");
        hm.remove("plum");
        System.out.println("Size after removing banana and plum: " + hm.size());
        System.out.println("containsKey(\"banana\"): " + hm.containsKey("banana"));
        System.out.println("containsValue(2): " + hm.containsValue(2));
        System.out.println("values: " + hm.values());
        MovieManager mm = new MovieManager(10_000, 0.75);
        mm.loadMovies("movies.csv");
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 2: (Searching by ID)");
        System.out.println("Finding movie with ID 101\n Movie found:\n" + mm.findMovieByID(65));
        System.out.println("\nFinding movie with ID 99999999\n Movie not found: " + mm.findMovieByID(99999999));
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 3: (Searching by genre)");
        List<Movie> movies = mm.getMoviesByGenre("Drama");
        if(movies != null){
          System.out.println("There are " + movies.size() + " movies with genre Drama");
          System.out.println("First ten movies of the list: ");
          print(movies, 10);
        }
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 4: (Searching by rating)");
        movies = mm.getMoviesByRating(4.5);
        if(movies != null){
          System.out.println("There are " + movies.size() + " movies with rating = 4.5");
          System.out.println("First ten movies of the list: ");
          print(movies, 10);
        }
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 5: (Top n movies by genre)");
        movies = mm.getTopMovies("Comedy", 20);
        if(movies != null){
           System.out.println("Top twenty movies with genre Comedy: ");
           print(movies, 20);
        }
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 6: (Top movies by votes and rating)");
        movies = mm.findHighlyRatedMovies(4.0, 10_000);
        if(movies != null){
          System.out.println("There are " + movies.size() + " movies with more than 10,000 votes and a rating higher than 4.0");
          System.out.println("Top ten movies of the list: ");
          print(movies, 10);
        }
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 7: (Custom sorting using quickSort, radixSort, and bucketSort)");
        List<MapEntry<String,List<Movie>>> list = mm.sortMoviesByGenreThenVotesThenRating();
        if(list != null && list.size() > 0){
          System.out.println("Sorted list of movies for genre Drama (Top 10)");
          for(MapEntry<String,List<Movie>> me: list){
            if(me.getKey().equals("Drama")){
                movies = me.getValue();
                int n = Math.min(movies.size(), 10);
                for(int i=movies.size()-1; i>=movies.size()-n; i--){
                  System.out.println(movies.get(i));
                }
            }
          }
          System.out.println("-".repeat(100));
          System.out.println("Sorted list of movies for genre Comedy (Top 10)");
          for(MapEntry<String,List<Movie>> me: list){
            if(me.getKey().equals("Comedy")){
                movies = me.getValue();
                int n = Math.min(movies.size(), 10);
                for(int i=movies.size()-1; i>=movies.size()-n; i--){
                  System.out.println(movies.get(i));
                }
            }
          }
        }
        System.out.println("-".repeat(100));
        System.out.println("\nTest case 8: (HashMap performance: Distribution of the entries)");
        mm.printDistribution();

        System.out.println("\nTest case 9: (Hash Maps performance: Different initial capacities)");
        MovieManager movieManager = null;
        for(int cap = 10_000; cap < 100_000; cap*=2){
            System.out.println("-".repeat(100));
            System.out.println("Initial Capacity: " + cap);
            movieManager = new MovieManager(cap, 0.75);
            movieManager.loadMovies("movies.csv");
            movieManager.printStatistics();
        }
        System.out.println("-".repeat(100));

        System.out.println("\nTest case 10: (Hash Maps performance: Different initial load factors)");
        for(double lf = 0.5; lf <= 1.5; lf *=1.5){
            System.out.println("-".repeat(100));
            System.out.println("Load Factor: " + lf);
            movieManager = new MovieManager(10_000, lf);
            movieManager.loadMovies("movies.csv");
            movieManager.printStatistics();
        }
        System.out.println("-".repeat(100));

    }
    /**
     * Method to print a list one element per line
     */
    public static void print(List<Movie> list, int n){
        int m = Math.min(n, list.size());
        for(int i= 0; i<m; i++){
            System.out.println(list.get(i));
        }
    }
}