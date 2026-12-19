using System.ComponentModel;
using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace Rezolvare.Database_Layer.Model;

[Table("Movies")]
public class Movie : IAuditable
{
    [Key] public int id { get; set; }

    [Required] [StringLength(500)] public string title { get; set; }

    [Column("release_year")] // Maps property to the specific SQL column name
    public int? release_year { get; set; }
    
    [Required] [StringLength(50)] public string language { get; set; } = "English";

    [Browsable(false)] [ForeignKey("Director")] public int id_director { get; set; }
    [Browsable(false)] public virtual Director Director { get; set; }
    
    [Browsable(false)] public int? id_composer { get; set; }
    
    [Browsable(false)] [ForeignKey("id_composer")] public virtual Composer Composer { get; set; }
    
    // Concurrency token for optimistic locking
    [Browsable(false)] [Timestamp] public byte[] RowVersion { get; set; }
    
    // Flag for deletion status
    [Browsable(false)] [Required] public bool isDeleted { get; set; } = false;
    
    // Timestamp for when it occured
    [Browsable(false)] public DateTime? DeletedAt { get; set; }
    
    // Who performed the action
    [Browsable(false)] [StringLength(100)] public string? DeletedBy { get; set; }
    
    // For column to column migration
    [Browsable(false)] public string? NormalizedTitle { get; set; }
    
    // For audit
    [Browsable(false)] public DateTime CreatedAt { get; set; }
    [Browsable(false)] [StringLength(100)] public string CreatedBy { get; set; } = "System";
    [Browsable(false)] public DateTime? UpdatedAt { get; set; }
    [Browsable(false)] [StringLength(100)] public string? UpdatedBy { get; set; }
}