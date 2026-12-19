using Newtonsoft.Json;
using Newtonsoft.Json.Serialization;

namespace MusicFestivalModel.domain;

public class Artist
{
    [JsonProperty("id")]
    public int Id { get; set; }
    
    [JsonProperty("name")]
    public string Name { get; set; }

    public Artist(int id, string name)
    {
        this.Id = id;
        this.Name = name;
    }

    public override string ToString()
    {
        return Id + Name;
    }
}