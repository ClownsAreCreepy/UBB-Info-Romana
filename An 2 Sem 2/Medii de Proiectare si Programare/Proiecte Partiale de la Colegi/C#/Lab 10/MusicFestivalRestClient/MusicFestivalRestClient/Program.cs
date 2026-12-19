using System.Net.Http.Headers;
using System.Net.Http.Json;
using MusicFestivalModel.domain;
using Newtonsoft.Json;

class MainClass
{
    static HttpClient client = new HttpClient(new LoggingHandler(new HttpClientHandler()));

    private static string URL_Base = "http://localhost:8080/shows";

    static async Task RunAsync()
    {
        client.BaseAddress = new Uri(URL_Base);
        client.DefaultRequestHeaders.Accept.Clear();
        client.DefaultRequestHeaders.Accept.Add(new MediaTypeWithQualityHeaderValue("application/json"));
        
        
        //findAll
        Console.WriteLine("Find all shows");
        List<Show> allShows = await GetAllShowsAsync("");
        Console.WriteLine("Shows all: " + allShows);
        
        //findOne
        Console.WriteLine("Find show by id");
        int showId = 1;
        Show show = await GetShowAsync("/shows/" + showId);
        Console.WriteLine("Show: " + show);
        
        //filter by date
        Console.WriteLine("Find shows by date");
        string date = "2025-08-12";
        List<Show> filteredShows = await GetAllShowsAsync("/shows?date=" + date);
        Console.WriteLine("Shows all: " + allShows);
        
        //save show
        Console.WriteLine("Create show");
        ShowDto toBeAdded = new ShowDto(DateTime.Now.ToString("yyyy-MM-dd HH:mm"), "Rrasnov", 500, 100, 2);
        Show addedShow = await CreateShowAsync("/shows", toBeAdded);
        Console.WriteLine("Added: " + addedShow);
        
        //update show
        //we will updating the show we just added
        Console.WriteLine("Update show");
        ShowDto newValues = new ShowDto(toBeAdded.Date, "Rrasnov", 450, 50, 2);
        Show updatedShow = await UpdateShowAsync("/shows/" + addedShow.Id, newValues);
        Console.WriteLine("Updated: " + updatedShow);
        
        //delete show
        //we will be deleting the show we just added
        Console.WriteLine("Delete show");
        int idToBeDeleted = addedShow.Id;
        String message = await DeleteShowAsync("/shows/" + idToBeDeleted);
        Console.WriteLine("Delete message: " + message);
    }
    
    static async Task<List<Show>> GetAllShowsAsync(string path)
    {
        HttpResponseMessage response = await client.GetAsync(path);
        if (response.IsSuccessStatusCode)
        {
            var responseString = await response.Content.ReadAsStringAsync();
            var shows = JsonConvert.DeserializeObject<List<Show>>(responseString);
            return shows;
        }
        return null;
    }

    static async Task<Show> GetShowAsync(string path)
    {
        HttpResponseMessage response = await client.GetAsync(path);
        if (response.IsSuccessStatusCode)
        {
            var responseString = await response.Content.ReadAsStringAsync();
            var show = JsonConvert.DeserializeObject<Show>(responseString);
            return show;
        }

        return null;
    }

    static async Task<Show> CreateShowAsync(string path, ShowDto showDto)
    {
        HttpResponseMessage response = await client.PostAsJsonAsync(path, showDto);
        if (response.IsSuccessStatusCode)
        {
            var responseString = await response.Content.ReadAsStringAsync();
            var show = JsonConvert.DeserializeObject<Show>(responseString);
            return show;
        }
        
        return null;
    }

    static async Task<string> DeleteShowAsync(string path)
    {
        HttpResponseMessage response = await client.DeleteAsync(path);
        if (response.IsSuccessStatusCode)
        {
            var responseString = await response.Content.ReadAsStringAsync();
            return responseString;
        }
        
        return null;
    }

    static async Task<Show> UpdateShowAsync(string path, ShowDto showDto)
    {
        HttpResponseMessage response = await client.PutAsJsonAsync(path, showDto);
        if (response.IsSuccessStatusCode)
        {
            var responseString = await response.Content.ReadAsStringAsync();
            var show = JsonConvert.DeserializeObject<Show>(responseString);
            return show;
        }
        
        return null;
    }
    
    public static void Main(string[] args)
    {
        RunAsync().Wait();
    }
}



public class LoggingHandler : DelegatingHandler
{
    public LoggingHandler(HttpMessageHandler innerHandler)
        : base(innerHandler)
    {
    }
    
    protected override async Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
    {
        Console.WriteLine("Request:");
        Console.WriteLine(request.ToString());
        if (request.Content != null)
        {
            Console.WriteLine(await request.Content.ReadAsStringAsync());
        }
        Console.WriteLine();
    
        HttpResponseMessage response = await base.SendAsync(request, cancellationToken);
    
        Console.WriteLine("Response:");
        Console.WriteLine(response.ToString());
        if (response.Content != null)
        {
            Console.WriteLine(await response.Content.ReadAsStringAsync());
        }
        Console.WriteLine();
    
        return response;
    }
        
        
}