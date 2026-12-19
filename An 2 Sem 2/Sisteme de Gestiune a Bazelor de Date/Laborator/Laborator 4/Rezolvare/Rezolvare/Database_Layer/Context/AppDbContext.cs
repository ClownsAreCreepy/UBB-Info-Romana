using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Logging;
using Rezolvare.Database_Layer.Model;
using Microsoft.Extensions.DependencyInjection;
using EFCoreSecondLevelCacheInterceptor;

namespace Rezolvare.Database_Layer.Context;

public class AppDbContext : DbContext
{
    // DbSets represent my tables
    // They're what we'll query against
    public DbSet<Director> Directors { get; set; }
    public DbSet<Movie> Movies { get; set; }

    // This holds the caching rules
    private static IServiceProvider _serviceProvider;

    static AppDbContext()
    {
        ServiceCollection services = new ServiceCollection();

        services.AddLogging();

        services.AddEFSecondLevelCache(options =>
            options.UseMemoryCacheProvider()
            );

        _serviceProvider = services.BuildServiceProvider();
    }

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
            .UseSqlServer(connectionString)
            .AddInterceptors(_serviceProvider.GetRequiredService<SecondLevelCacheInterceptor>())
            .AddInterceptors(new SlowQueryInterceptor());
    }

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        // Here we define extra rules, like the 1:N relationship
        modelBuilder.Entity<Director>()
            .HasMany(d => d.movies)
            .WithOne(m => m.Director)
            .HasForeignKey(m => m.id_director);
    }
}