using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.ChangeTracking;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;
using Rezolvare.Database_Layer.Model;

namespace Rezolvare.Database_Layer.Context;

public class AppDbContext : DbContext
{
    // DbSets represent my tables
    // They're what we'll query against
    public DbSet<Director> Directors { get; set; }
    public DbSet<Movie> Movies { get; set; }
    
    public DbSet<Composer> Composers { get; set; }

    protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder)
    {
        // Setup Configuration from appsettings.json
        IConfigurationRoot configuration = new ConfigurationBuilder()
            .SetBasePath(Directory.GetCurrentDirectory())
            .AddJsonFile("appsettings.json")
            .Build();

        String connectionString = configuration.GetConnectionString("DefaultConnection");

        // Configure EF core to use SQL server + lazy loading + connection pooling
        optionsBuilder
            .UseLazyLoadingProxies()
            .LogTo(Console.WriteLine, LogLevel.Information)
            .UseSqlServer(connectionString);
    }

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        // Here we define extra rules, like the 1:N relationship
        modelBuilder.Entity<Director>()
            .HasMany(d => d.movies)
            .WithOne(m => m.Director)
            .HasForeignKey(m => m.id_director);

        modelBuilder.Entity<Movie>()
            .Property(m => m.language)
            .HasDefaultValue("English");

        modelBuilder.Entity<Composer>()
            .HasMany(c => c.movies)
            .WithOne(m => m.Composer)
            .HasForeignKey(m => m.id_composer)
            .OnDelete(DeleteBehavior.SetNull);

        // CREATE INDEX idx1 ON Movies (id_director)
        modelBuilder.Entity<Movie>().HasIndex(m => m.id_director);
        
        // CREATE INDEX idx2 ON Movies (title)
        modelBuilder.Entity<Movie>().HasIndex(m => m.title);

        // Filters out soft-deleted records from the views
        modelBuilder.Entity<Movie>().HasQueryFilter(m => !m.isDeleted);
    }

    public override int SaveChanges()
    {
        IEnumerable<EntityEntry> entries = ChangeTracker
            .Entries()
            .Where(e => e.Entity is IAuditable && (e.State == EntityState.Added || e.State == EntityState.Modified));
        string currentUser = "Admin_User";

        foreach (EntityEntry entry in entries)
        {
            IAuditable auditable = (IAuditable)entry.Entity;
            if (entry.State == EntityState.Added)
            {
                auditable.CreatedAt = DateTime.Now;
                auditable.CreatedBy = currentUser;
            }
            else if (entry.State == EntityState.Modified)
            {
                auditable.UpdatedAt = DateTime.Now;
                auditable.UpdatedBy = currentUser;

                entry.Property("CreatedAt").IsModified = false;
                entry.Property("CreatedBy").IsModified = false;
            }
        }

        return base.SaveChanges();
    }
}