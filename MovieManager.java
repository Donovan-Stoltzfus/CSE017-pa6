import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Comparator;

public class MovieManager {
    private HashMap<Integer, Movie> moviesByID;
    private HashMap<String, List<Movie>> moviesByGenre;
    private HashMap<Double, List<Movie>> moviesByRating;
    /**
     * Constructor with two parameters
     * @param initialCapacity of the three hashmaps
     * @param loadFactor the load factor of the three hashmaps
     * O(logn)
     */
    public MovieManager(int initialCapacity, double loadFactor){
        moviesByID = new HashMap<Integer, Movie>(initialCapacity, loadFactor);
        moviesByGenre = new HashMap<String, List<Movie>>(initialCapacity, loadFactor);
        moviesByRating = new HashMap<Double, List<Movie>>(initialCapacity, loadFactor);
    }
    /**
     * Method to read the movie information from a CSV file
     * @param filename the file to read data from
     * O(n)
     */
    public void loadMovies(String filename){
        try {
            File file = new File(filename);
            Scanner readFile = new Scanner(file);
            while (readFile.hasNext()) {
                String[] tokens = readFile.nextLine().split(",");
                int ID = Integer.parseInt(tokens[0]);
                String title = tokens[1];
                String genre = tokens[2];
                int votes = Integer.parseInt(tokens[3]);
                double rating = Double.parseDouble(tokens[4]);
                Movie movie = new Movie(ID, title, genre, votes, rating);
                List<Movie> genreList = getMoviesByGenre(genre);
                genreList.add(movie);
                List<Movie> ratingList = getMoviesByRating(rating);
                ratingList.add(movie);
                moviesByID.put(ID, movie);
                moviesByGenre.put(genre, genreList);
                moviesByRating.put(rating, ratingList);
            }
        } catch(FileNotFoundException e) {
            System.out.println("File not found. ");
        }
    }
    /**
     * Method to lookup a movie using the id
     * @param id the id of the movie being looked up
     * @return the movie object if found, null otherwise
     * O(1)
     */
    public Movie findMovieByID(int id){
        return moviesByID.get(id);
    }
    /**
     * Method to get the list of movies of a given genre
     * @param genre the genre being looked up
     * @return the list of movies of the given genre
     * O(1)
     */
    public List<Movie> getMoviesByGenre(String genre){
        List<Movie> list = moviesByGenre.get(genre);
        if (list == null) {
            return new ArrayList<Movie>();
        }
        return list;
    }
    /**
     * Method to get the list of movies of a given rating
     * @param rating the genre being looked up
     * @return the list of movies of the given rating
     * O(1)
     */
    public List<Movie> getMoviesByRating(double rating){
        List<Movie> list = moviesByRating.get(rating);
        if (list == null) {
            return new ArrayList<Movie>();
        }
        return list;
    }
    /**
     * Method to get the top n rated movies with a given genre
     * @param genre of the movies being looked up
     * @param n the number of movies to return
     * @return the list of the n top rated (rating then votes) movies of the given genre
     * O(nlogn)
     */
    public List<Movie> getTopMovies(String genre, int n){
        List<Movie> movieList = moviesByGenre.get(genre);
        ArrayList<Movie> topMovies = new ArrayList<>();
        movieList.sort(MovieComparators.byRatingThenVotes());
        for (int i = 0; i < n; i++) {
            topMovies.add(movieList.get(i));
        }
        return topMovies;
    }
    /**
     * Method to get the list of highly rated movies
     * @param minRating the minimum rating the movies should have
     * @param minVotes the minimum number of votes the movies should have
     * @return the list of movies meeting the given crietria sorted by rating in descending order
     * O(n)
     */
    public List<Movie> findHighlyRatedMovies(double minRating, int minVotes){
        List<Movie> topMovies = new ArrayList<>();
        List<Double> ratings = moviesByRating.keySet();
        for (Double rating : ratings) {
            if (rating >= minRating) {
                List<Movie> movies = moviesByRating.get(rating);
                for (Movie movie : movies) {
                    if (movie.getVotes() >= minVotes) {
                        topMovies.add(movie);
                    }
                }
            }
        }
        topMovies.sort(MovieComparators.byRating());
        return topMovies;
    }
    /**
     * Sort the list of movies by genre, then by number of votes, and finally by rating
     * uses quicksort to sort by genre, radix sort to sort by number of votes, and bucket sort to sort by rating
     * @return the list of movies sorted by genre in ascending order, number of votes in ascending order, then by rating in ascending order
     * O(nlogn)
     */
    public List<MapEntry<String, List<Movie>>> sortMoviesByGenreThenVotesThenRating(){
        if(moviesByGenre != null){
            List<MapEntry<String,List<Movie>>> allMovies = moviesByGenre.toList();
            quickSort(allMovies, 0, allMovies.size()-1);
            
            for(MapEntry<String,List<Movie>> me: allMovies){
                radixSort(me.getValue());
            }
            for(MapEntry<String,List<Movie>> me: allMovies){
                bucketSort(me.getValue());
            }
            
            return allMovies;
        }
        return null;
    }
    /**
     * quickSort algorithm for a list of pairs (genre, list of movies)
     * @param list the list of movies to be sorted
     * @param start the index of the start of the current part
     * @param end the index of the end of the current part
     * O(nlogn)
     */
    private void quickSort(List<MapEntry<String, List<Movie>>> list, int first, int last){
        //Base case --> only one element in list, so list is sorted
        if (last <= first) {
            return;
        }
        //Recursively sort upper and lower halves in same way
        int lowEndIndex = partition(list, first, last);
        quickSort(list, first, lowEndIndex);
        quickSort(list, lowEndIndex + 1, last);
    }
    /**
     * Method to partition a list in two parts
     * @param list the list to partition
     * @param first the starting index of the part to partion in list
     * @param last the ending index of the part to partition in list
     * @return the index of the pivot
     * O(n)
     */
    private int partition(List<MapEntry<String, List<Movie>>> list, int first, int last){
        int midpoint = first + (last - first) / 2;
        //pivot stores the genre to be compared to
        String pivot = list.get(midpoint).getKey();
        boolean done = false;
        while (!done) {
            //Move first and last pointers until elements needing to be swapped are found
            while (list.get(first).getKey().compareTo(pivot) < 0) {
                first++;
            }
            while (list.get(last).getKey().compareTo(pivot) > 0) {
                last--;
            }
            // If all elements have been swapped, continue to next iteration
            if (first >= last) {
                done = true;
            } else {
                //swap elements
                MapEntry<String, List<Movie>> temp = list.get(first);
                list.set(first, list.get(last));
                list.set(last, temp);
                //update first and last pointers
                first++;
                last--;
            }
        }
        return last;
    }
    /**
     * radixSort algorithm to sort a list of movies by number of votes
     * @param list to be sorted
     * O(n)
     */
    private void radixSort(List<Movie> list){
        // Find the max length, in number of digits
        int numDigits = 0;
        for (Movie movie : list) {
            int nextDigits = (movie.getVotes() + "").length();
            if (nextDigits > numDigits) {
                numDigits = nextDigits;
            }
        }
        //Start with least significant digits
        int powTen = 1;
        for (int digitIndex = 0; digitIndex < numDigits; digitIndex++) {
            ArrayList<Movie>[] buckets = new ArrayList[10];
            for (int i = 0; i < 10; i++) {
                buckets[i] = new ArrayList<>();
            }
            for (Movie movie : list) {
                int bucketIndex = (movie.getVotes() / powTen) % 10;
                buckets[bucketIndex].add(movie);
            }
            int listIndex = 0;
            for (int i = 0; i < 10; i++) {
                for (Movie movie : buckets[i]) {
                    list.set(listIndex, movie);
                    listIndex++;
                }
            }
            powTen *= 10;
        }
    }
    /**
     * Method to find the maximum value of the number of votes in a list of movies
     * @param list of the movies
     * @return the largest value of number of votes
     * O(n)
     */
    private int maxVotes(List<Movie> list){
        int maxVotes = 0;
        for (Movie movie : list) {
            int nextVotes = movie.getVotes();
            if (nextVotes > maxVotes) {
                maxVotes = nextVotes;
            }
        }
        return maxVotes;
    }
    /**
     * Method to find the maximum value of the ratings in list
     * @param list the list of movies
     * @return the largest value of the ratings multiplied by 10 and returned as an int
     * O(n)
     */
    private int maxRating(List<Movie> list){
        int maxRating = 0;
        for (Movie movie : list) {
            int nextRating = (int) movie.getRating() * 10;
            if (nextRating > maxRating) {
                maxRating = nextRating;
            }
        }
        return maxRating;
    }

    /**
     * bucketSort algorithm to sort a list of movies by rating
     * @param list the list of movies to be sorted
     * uses the value of the rating multiplied by 10 as an int to select the bucket
     * O(n)
     */
    private void bucketSort(List<Movie> list){
        //Find the highest rating in the list
        int maxRating = 0;
        for (Movie movie : list) {
            int nextRating = (int) movie.getRating() * 10;
            if (nextRating > maxRating) {
                maxRating = nextRating;
            }
        }
        //Create enough buckets to hold 0 to that rating, loop through movies and fill buckets
        ArrayList<Movie>[] buckets = new ArrayList[maxRating + 1];
        for (Movie movie : list) {
            int rating = (int) movie.getRating() * 10;
            if (buckets[rating] == null) {
                buckets[rating] = new ArrayList<Movie>();
            }
            buckets[rating].add(movie);
        }
        //
        int listIndex = 0;
        for (int i = 0; i < buckets.length; i++) {
            ArrayList<Movie> bucket = buckets[i];
            if (bucket != null) {
                for (Movie movie : bucket) {
                    list.set(listIndex, movie);
                    listIndex++;
                }
            }
        }
    }
    /**
     * Method to print performance measurements of the hash tables
     * for each hash table, print: (on the same line)
     * 1. name of the hashtable
     * 2. size
     * 3. capacity
     * 4. load factor
     * 5. number of rehash operations
     * 6. average chain length
     * 7. longest chain length
     * O(n)
     */
    public void printStatistics(){
        System.out.println("Performance of the three hashmaps");
        System.out.printf("%-10s\t%-10s\t%-10s\t%-12s\t%-12s\t%-15s\t%-15s\n", "HashMap", "Size", "Capacity", "LoadFactor", "RehashCount", "AverageChain", "LongestChain");
        System.out.printf("%-10s\t", "moviesByID");
        if(moviesByID != null)
            moviesByID.printStatistics();
        System.out.printf("%-10s\t", "moviesByGenre");
        if(moviesByGenre != null)
            moviesByGenre.printStatistics();
        System.out.printf("%-10s\t", "moviesByRating");
        if(moviesByRating != null)
            moviesByRating.printStatistics();
    }
    /**
     * Method to print the distribution of entries in the three hash tables
     * invokes the private method printDistribution for each hash table
     * O(n)
     */
    public void printDistribution(){
        System.out.println("Distribution moviesByID");
        if(moviesByID != null)
            printDistribution(moviesByID);
        System.out.println("-".repeat(100));
        System.out.println("Distribution moviesByGenre");
        if(moviesByGenre != null)
            printDistribution(moviesByGenre);
        System.out.println("-".repeat(100));
        System.out.println("Distribution moviesByRating");
        if(moviesByRating != null)
            printDistribution(moviesByRating);
    }
    /**
     * Private method to print the distribution of entries of a given hash table
     * @param hm the hashmap for which the distribution is printed
     * invokes getDistribution() on each hash table and prints the elements of the returned array on the same line
     * O(n)
     */
    private <K,V> void printDistribution(HashMap<K,V> hm){
        int[] distribution = hm.getDistribution();
        for (int i = 0; i < distribution.length; i++) {
            System.out.printf("%-8d", i);
        }
        System.out.println();
        for (int i = 0; i < distribution.length; i++) {
            System.out.printf("%-8d", distribution[i]);
        }
        System.out.println();
    }

}
