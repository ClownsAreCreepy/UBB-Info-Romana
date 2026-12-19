using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace Rezolvare.Database_Layer.Model;

[Table("Directors")] // Maps the class to the "Directors" table
public class Director
{
    // Primary key
    [Key] public int id { get; set; }

    [Required] [StringLength(100)] public string nume { get; set; }

    // 1 director -> many movies
    // virtual to enable Lazy Loading
    public virtual ICollection<Movie> movies { get; set; }
}