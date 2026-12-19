using System.ComponentModel;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace Rezolvare.Database_Layer.Model;

[Table("Directors")] // Maps the class to the "Directors" table
public class Director : IAuditable
{
    // Primary key
    [Key] public int id { get; set; }

    [Required] [StringLength(100)] public string nume { get; set; }

    // 1 director -> many movies
    // virtual to enable Lazy Loading
    public virtual ICollection<Movie> movies { get; set; }

    // For audit
    [Browsable(false)] public DateTime CreatedAt { get; set; }
    [Browsable(false)] [StringLength(100)] public string CreatedBy { get; set; } = "System";
    [Browsable(false)] public DateTime? UpdatedAt { get; set; }
    [Browsable(false)] [StringLength(100)] public string? UpdatedBy { get; set; }
}