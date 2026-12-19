using Newtonsoft.Json;

namespace MusicFestivalModel.domain;

public class ShowDto
{
    
    [JsonProperty("date")]
    public string Date { get; set; }
    
    [JsonProperty("location")]
    public string Location { get; set; }
    
    [JsonProperty("numberOfAvailableSeats")]
    public int NumberOfAvailableSeats { get; set; }
    
    [JsonProperty("numberOfTakenSeats")]
    public int NumberOfTakenSeats { get; set; }
    
    [JsonProperty("idArtist")]
    public int IdArtist { get; set; }

    public ShowDto(string date, string location, int numberOfAvailableSeats, int numberOfTakenSeats, int idArtist)
    {
        Date = date;
        Location = location;
        NumberOfAvailableSeats = numberOfAvailableSeats;
        NumberOfTakenSeats = numberOfTakenSeats;
        IdArtist = idArtist;
    }
}