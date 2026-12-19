using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace Rezolvare.Database_Layer.Model;

[Table("Composers")]
public class Composer
{
    [Key]
    public int id { get; set; }
    
    [Required]
    [StringLength(50)]
    public string name { get; set; }

    public virtual ICollection<Movie> movies { get; set; } = new List<Movie>();
}