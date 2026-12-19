using Newtonsoft.Json;

namespace MusicFestivalModel.domain;

public class Show
{
    [JsonProperty("id")]
    public int Id { get; set; }
    
    [JsonProperty("date")]
    public DateTime Date { get; set; }
    
    [JsonProperty("location")]
    public string Location { get; set; }
    
    [JsonProperty("numberOfAvailableSeats")]
    public int NumberOfAvailableSeats { get; set; }
    
    [JsonProperty("numberOfTakenSeats")]
    public int NumberOfTakenSeats { get; set; }
    
    [JsonProperty("artist")]
    public Artist Artist { get; set; }

    public Show(int id, DateTime date, string location, int numberOfAvailableSeats, int numberOfTakenSeats, Artist artist)
    {
        Id = id;
        Date = date;
        Location = location;
        NumberOfAvailableSeats = numberOfAvailableSeats;
        NumberOfTakenSeats = numberOfTakenSeats;
        Artist = artist;
    }
}

