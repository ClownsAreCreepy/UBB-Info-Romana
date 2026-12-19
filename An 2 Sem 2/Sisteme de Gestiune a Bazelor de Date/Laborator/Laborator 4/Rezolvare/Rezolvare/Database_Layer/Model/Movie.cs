using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace Rezolvare.Database_Layer.Model;

[Table("Movies")]
public class Movie
{
    [Key] public int id { get; set; }

    [Required] [StringLength(100)] public string title { get; set; }

    [Column("release_year")] // Maps property to the specific SQL column name
    public int? release_year { get; set; }

    [ForeignKey("Director")] public int id_director { get; set; }

    public virtual Director Director { get; set; }
}