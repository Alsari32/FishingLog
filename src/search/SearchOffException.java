package search;
import java.io.IOException;

public class SearchOffException extends IOException
{
    public SearchOffException()
    {
        super("Search is turned off");
    }
}