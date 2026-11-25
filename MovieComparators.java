import java.util.Comparator;

public class MovieComparators {
    /**
     * Method to get a comparator by genre for type Movie
     * @return a comparator that compares two movies by genre in ascending order
     */
    public static Comparator<Movie> byGenre(){
        return Comparator.comparing(Movie::getGenre);
    }
    /**
     * Method to get a comparator by rating for type Movie
     * @return a comparator that compares two movies by rating in descending order
     */
    public static Comparator<Movie> byRating(){
        return Comparator.comparing(Movie::getRating).reversed();
    }
    /**
     * Method to get a comparator by rating then votes for type Movie
     * @return a comparator that compares two movies by rating in descending order, then by number of votes in descending order
     */
    public static Comparator<Movie> byRatingThenVotes(){
        return Comparator.comparing(Movie::getRating).reversed()
                         .thenComparing(Movie::getVotes).reversed();
    }
}
